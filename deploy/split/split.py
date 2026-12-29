"""CI32 split operator. No implicit projects, builds, pulls or volume removal."""
import argparse
import gzip
import hashlib
import ipaddress
import json
import os
from pathlib import Path
import re
import subprocess
import sys

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.path.insert(0, str(HERE.parent))
import ops

MANIFEST = ROOT/'evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json'
ROLES = {'web': ['app', 'nginx'], 'db': ['mysql'], 'restore': ['mysql']}
Q = 'QUEUENEXUS_'


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def private(value):
    ip = ipaddress.IPv4Address(value)
    require(any(ip in ipaddress.ip_network(n) for n in
                ('10.0.0.0/8', '172.16.0.0/12', '192.168.0.0/16')), 'private IPv4 required')
    return str(ip)


def hostname(value):
    require(len(value) <= 253 and '.' in value and not value.replace('.', '').isdigit()
            and all(re.fullmatch('[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?', label)
                    for label in value.split('.')), 'use a lower-case DNS name')
    return value


def compose_context(args):
    """Validate the role and resolve its existing Compose invocation without starting it."""
    role = args.role
    web = role == 'web'
    project = args.project
    require(re.fullmatch('qn54[a-z0-9]{1,16}'+role, project), 'expected qn54<id>'+role)
    directory = ROOT/'.local-secrets'/project
    require(directory.resolve() == directory and directory.stat().st_mode & 0o077 == 0,
            'private project directory required')
    settings = directory/'settings'
    require(not settings.is_symlink() and settings.is_file(), 'missing role settings')
    values = ops.read_env(settings)
    required = {'DB_NAME', 'DB_IP', 'HTTPS_NAME', 'HTTPS_BIND', 'HTTPS_PORT'} if web else {'DB_BIND'}
    require(set(values) == required, 'unexpected or missing role settings')
    local = args.local
    if web:
        hostname(values['DB_NAME'])
        if not (local and values['HTTPS_NAME']=='localhost'):
            hostname(values['HTTPS_NAME'])
        private(values['DB_IP'])
        require(values['HTTPS_PORT'] == ('18541' if local else '443'), 'unexpected port')
        bind = values['HTTPS_BIND']
        require(bind == '127.0.0.1' if local else private(bind), 'loopback required')
        values[Q+'HTTPS_BIND_ADDRESS'] = bind
        values[Q+'HTTPS_PORT'] = values['HTTPS_PORT']
    else:
        private(values['DB_BIND'])
    values[Q+'DB_USER'] = 'qn_app'
    values['SPLIT_DIR'] = str(directory)
    keys = {'DB_PASSWORD':'mysql_db_password'}
    files = ['db_trust'] if web else ['db_ca','db_cert','db_key']
    if web:
        keys.update(TLS_CERTIFICATE='https_certificate', TLS_PRIVATE_KEY='https_private_key')
        for name in ['delivery_active_key','delivery_keys','platform_fingerprint_active_key',
                     'platform_fingerprint_keys']:
            keys[name.upper()] = name
        if args.bootstrap:
            for suffix in ['username','password','enabled']:
                keys['PLATFORM_BOOTSTRAP_'+suffix.upper()] = 'platform_bootstrap_'+suffix
    else:
        keys['MYSQL_ROOT_PASSWORD'] = 'mysql_root_password'
    for key, name in keys.items():
        values[Q+key+'_FILE'] = str(directory/name)
    for name in files + list(keys.values()):
        f = directory/name
        require(f.is_file() and not f.is_symlink() and f.stat().st_size and
                f.stat().st_mode & 0o777 == 0o600, 'invalid secret file: '+name)
    password = (directory/'mysql_db_password').read_bytes()
    require(re.fullmatch(rb'[A-Za-z0-9_-]{32,128}', password), 'invalid DB credential format')
    if not web:
        root = (directory/'mysql_root_password').read_bytes()
        require(root != password and re.fullmatch(rb'[A-Za-z0-9_-]{32,128}',root),
                'invalid or reused root credential')
    release = ops.release_record(argparse.Namespace(release_manifest=MANIFEST))
    env = {'PATH':os.environ['PATH'], 'HOME':os.environ['HOME'], 'COMPOSE_DISABLE_ENV_FILE':'1'}
    for name in ROLES[role]:
        record = release['images'][name]
        image = record['tag']
        if name == 'app' and project == 'qn54demoweb' and not local:
            # Only the one owner-installed RC2 can become the normal start/restart selection.
            state = Path('/var/lib/qn-ci32')
            if getattr(args, 'action', None) in ('start','stop','restart'):
                require(not (state/'transition-pending').exists(), 'private release transition requires reconciliation')
            marker = state/'active-rc2.json'
            try:
                active = marker.lstat()
            except FileNotFoundError:
                active = None
            if active is not None:
                require(state.resolve() == state and state.stat().st_uid == 0 and
                        state.stat().st_mode & 0o777 == 0o700, 'untrusted release directory')
                approved = state/'rc2.json'
                for path in (marker, approved):
                    require(path.is_file() and not path.is_symlink() and path.stat().st_uid == 0
                            and path.stat().st_mode & 0o777 == 0o600, 'untrusted release selection')
                raw = approved.read_bytes()
                require(hashlib.sha256(raw).hexdigest() == marker.read_text(), 'RC2 approval drift')
                record = json.loads(raw)
                image = 'queuenexus:approved-rc2'
        identity = subprocess.check_output(['docker','image','inspect',image,'--format',
                                            '{{.Id}} {{.Architecture}}'],env=env,text=True).split()
        require(identity[0] in (record['docker_image_id'],record['config_digest'])
                and identity[1:] == ['amd64'], 'wrong CI32 identity: '+name)
        key = {'app':'APP','nginx':'INGRESS','mysql':'MYSQL'}[name]
        values[Q+key+'_IMAGE'] = image
    env.update(values)
    prefix = ['docker','compose','--project-directory',str(ROOT),'--env-file','/dev/null',
              '-p',project,'-f',str(HERE/('web.yaml' if web else 'db.yaml'))]
    if web:
        prefix.extend(['-f','compose.production-keys.yaml'])
        if args.bootstrap:
            prefix.extend(['-f','compose.bootstrap.yaml'])
    if local:
        require(project in ('qn541'+role, 'qn541copyrestore' if role=='restore' else 'qn541'+role), 'reserved synthetic project only')
        prefix.extend(['-f',str(HERE/('local-'+role+'.yaml'))])

    return prefix, env, directory


def execute(args):
    role = args.role
    project = args.project
    web = args.role == 'web'
    prefix, env, directory = compose_context(args)

    def dc(*cmd, **kwargs):
        return subprocess.run(prefix+list(cmd), cwd=ROOT, env=env, check=True, **kwargs)

    dc('config','--quiet')
    action = args.action
    if action == 'validate':
        return
    if action == 'stop':
        dc('stop')
        return
    if action in ('start','restart'):
        if action == 'restart':
            dc('stop')
        dc('up','--no-build','--pull','never','-d','--wait','--wait-timeout','240')
        return
    if action == 'smoke':
        require(web, 'web only')
        values = ops.read_env(directory/'settings')
        bind = values['HTTPS_BIND']
        local = args.local
        name,port = values['HTTPS_NAME'],values['HTTPS_PORT']
        base = ['curl','--disable','--silent','--show-error','--max-time','12','--noproxy','*',
                '--resolve',f'{name}:{port}:{bind}']
        if local:
            base += ['--cacert',str(directory/'https_certificate')]
        for route, expected in [('/actuator/health/readiness','200'),('/platform/login','200'),
                                ('/t/qn49-no-such-tenant','404')]:
            result = subprocess.check_output(base+['-o','/dev/null','-w','%{http_code}',
                                                    f'https://{name}:{port}'+route],text=True)
            require(result == expected,'unexpected HTTPS result for '+route)
        print('Trusted HTTPS probes passed')
        return

    require(not web and args.archive, 'database role and --archive required')
    archive = Path(args.archive).absolute()
    side = Path(str(archive)+'.json')
    client = ['exec','-T','mysql','sh','-ec',
              'export MYSQL_PWD=$(cat /run/secrets/mysql_db_password); exec "$@" -h127.0.0.1 -u "$MYSQL_USER" queuenexus','sh']
    if action == 'backup':
        require(role == 'db' and not side.exists(), 'new backup pair required on db')
        with archive.open('xb') as raw:
            with gzip.GzipFile(fileobj=raw,mode='wb',mtime=0) as stream:
                with subprocess.Popen(prefix+client+['mysqldump','--single-transaction','--quick',
                     '--routines','--triggers','--events','--set-gtid-purged=OFF','--no-tablespaces'],
                     stdout=subprocess.PIPE,cwd=ROOT,env=env) as proc:
                    while chunk := proc.stdout.read(1048576):
                        stream.write(chunk)
                    require(proc.wait()==0,'partial dump; quarantine archive')
        with side.open('x') as output:
            json.dump(dict(source_project=project, database='queuenexus',
                           sha256=ops.sha256_file(archive)),output)
    else:
        require(role == 'restore' and args.confirm == project, 'confirm separate restore project')
        record = json.loads(side.read_text())
        require(record['database']=='queuenexus' and record['source_project']!=project and
                record['sha256']==ops.sha256_file(archive),'invalid archive')
        count = dc(*client,'mysql','-Nse',
                   "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='queuenexus'",
                   stdout=subprocess.PIPE).stdout.strip()
        require(count==b'0','nonempty restore target')
        with gzip.open(archive,'rb') as source:
            while source.read(1048576):
                pass
            source.seek(0)
            with subprocess.Popen(prefix+client+['mysql'],stdin=subprocess.PIPE,cwd=ROOT,env=env) as proc:
                while chunk := source.read(1048576):
                    proc.stdin.write(chunk)
                proc.stdin.close()
                require(proc.wait()==0,'partial restore; isolate target')


if __name__ == '__main__':
    os.umask(0o077)
    parser = argparse.ArgumentParser()
    parser.add_argument('role',choices=ROLES)
    parser.add_argument('project')
    parser.add_argument('action',choices=['validate','start','stop','restart','smoke','backup','restore'])
    parser.add_argument('--local',action='store_true')
    parser.add_argument('--bootstrap',action='store_true')
    parser.add_argument('--archive')
    parser.add_argument('--confirm')
    args = parser.parse_args()
    require(not args.bootstrap or (args.role=='web' and args.action in ('validate','start')),
            'bootstrap only for first web start')
    execute(args)
