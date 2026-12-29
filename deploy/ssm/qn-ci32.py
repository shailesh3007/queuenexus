"""Owner-armed app-only operation. Default mode is the original CI32 rehearsal."""
from argparse import Namespace
import base64
from contextlib import contextmanager
from datetime import datetime
import fcntl
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import signal
import stat
import subprocess
import sys
import tempfile
import time

ROOT = Path('/opt/qn')
STATE = Path('/var/lib/qn-ci32')
PROJECT = 'qn54demoweb'
REGION = 'ap-south-1'
ACCOUNT = '889286808064'
INSTANCE = 'i-09b37246d73d250de'
BUCKET = 'queuenexus-release-artifacts-mumbai'
KEY = 'releases/ci32/app.tar'
PIN = '6c66b3eebc1b6d9e158b31256fec6e3fefe18a880b66ef682b5728c046cef053'
ENV = {'HOME': '/root', 'PATH': '/usr/local/bin:/usr/bin:/bin', 'LC_ALL': 'C',
       'AWS_IGNORE_CONFIGURED_ENDPOINT_URLS': 'true', 'AWS_MAX_ATTEMPTS': '1',
       'AWS_CONFIG_FILE': '/dev/null', 'AWS_SHARED_CREDENTIALS_FILE': '/dev/null',
       'AWS_EC2_METADATA_V1_DISABLED': 'true', 'AWS_PAGER': ''}
RESULTS = {0: 'DEPLOYMENT_SUCCESS', 20: 'PREFLIGHT_REJECTED',
           30: 'DEPLOYMENT_FAILED_ROLLBACK_VERIFIED', 40: 'DEPLOYMENT_FAILED_ROLLBACK_UNPROVEN'}


def check(ok):
    if not ok:
        raise ValueError('verification rejected')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def protected(path, private=False):
    info = path.lstat()
    check(path.resolve() == path and info.st_uid == 0 and not info.st_mode & 0o022)
    check(stat.S_ISREG(info.st_mode) or stat.S_ISDIR(info.st_mode))
    if private:
        check(stat.S_IMODE(info.st_mode) == (0o700 if path.is_dir() else 0o600))
    return path


@contextmanager
def lock(directory):
    with (directory/'lock').open('a') as handle:
        fcntl.flock(handle, fcntl.LOCK_EX | fcntl.LOCK_NB)
        yield


def run(*args, env=ENV, timeout=20):
    return subprocess.check_output(args, cwd=ROOT, env=env, stderr=subprocess.DEVNULL,
                                   stdin=subprocess.DEVNULL, timeout=timeout)


def aws(service, action, *options):
    return json.loads(run('/usr/local/bin/aws', service, action, '--no-cli-pager',
                          '--region', REGION, '--output', 'json', *options, timeout=90))


def validate_ticket(ticket, now, key=KEY):
    check(ticket['key'] == key and ticket['bucket'] == BUCKET and ticket['project'] == PROJECT)
    v = ticket['version']
    check(v.lower() != 'null' and re.fullmatch(r'[A-Za-z0-9._~+/=-]{1,1024}', v))
    check(type(ticket['issued']) is int and type(ticket['expires']) is int)
    check(ticket['issued'] <= now < ticket['expires'] <= ticket['issued'] + 1800)
    check(ticket['expires'] - now >= 600 and ticket['approved'] is True)
    for name in ['summary_sha256', 'history_sha256', 'backup_sha256', 'review_sha256']:
        check(re.fullmatch('[0-9a-f]{64}', ticket[name]) and ticket[name] != '0'*64)
    check(type(ticket['bytes']) is int and 0 < ticket['bytes'] <= 256*1024**2)


def stamp(value):
    # Trivy emits Go RFC3339Nano. Python 3.10 only parses microseconds.
    check(re.fullmatch(r'\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?(?:Z|[+-]\d\d:\d\d)',value))
    value = re.sub(r'\.(\d{1,9})',lambda m: '.' + m[1][:6].ljust(6,'0'),value)
    date = datetime.fromisoformat(value.replace('Z','+00:00'))
    check(date.tzinfo is not None)
    return date.timestamp()


def security(raw, ticket, release, now):
    check(sha(raw) == ticket['summary_sha256'])
    gate = json.loads(raw)
    check(gate['policy'] == 'SD-04: unresolved Critical/High/Unknown block; no dispositions approved' and gate['scanner'] == 'Trivy 0.77.0')
    for name in ('db', 'java-db'):
        db = gate['databases'][name]
        check(stamp(db['updated_at']) <= now and stamp(db['next_update']) >= ticket['expires'])
    for name in ('app', 'runtime', 'mysql', 'nginx'):
        report = gate['artifacts'][name]
        check(report['config_digest'] == release['images'][name]['config_digest'])
        check(now-86400 <= stamp(report['scan_created_at']) <= now)
        rows = report['finding_rows']
        check(set(rows) == {'UNKNOWN', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'})
        check(all(type(v) is int and v >= 0 for v in rows.values()))
        check(not any(rows[s] for s in ('UNKNOWN', 'HIGH', 'CRITICAL')))


def headroom(path, size):
    disk = shutil.disk_usage(path)
    fs = os.statvfs(path)
    check(disk.free - size > max(3*1024**3, disk.total//4))
    check(fs.f_favail > max(1024, fs.f_files//5))
    # Leave room for the JVM cold start beyond the private worksheet floor.
    available = next(line for line in Path('/proc/meminfo').read_text().splitlines()
                     if line.startswith('MemAvailable:'))
    check(int(available.split()[1]) >= 384*1024)


def fetch(ticket, target, digest):
    caller = aws('sts', 'get-caller-identity')
    expected = f'arn:aws:sts::{ACCOUNT}:assumed-role/QueueNexus-App-EC2-Role/{INSTANCE}'
    check(caller['Account'] == ACCOUNT and caller['Arn'] == expected)
    version = ticket['version']
    target_args = ('--bucket', BUCKET, '--expected-bucket-owner', ACCOUNT,
               '--key', ticket['key'], '--version-id='+version, '--checksum-mode', 'ENABLED')
    head = aws('s3api', 'head-object', *target_args)
    check(head['VersionId'] == version and head['ContentLength'] == ticket['bytes'])
    check(head['ServerSideEncryption'] == 'AES256')
    checksum = base64.b64encode(bytes.fromhex(digest)).decode()
    check(head['ChecksumSHA256'] == checksum)
    meta = aws('s3api', 'get-object', *target_args, str(target))
    check(meta['VersionId'] == version and meta['ServerSideEncryption'] == 'AES256')
    check(meta['ContentLength'] == target.stat().st_size == ticket['bytes'])
    check(meta['ChecksumSHA256'] == checksum)
    with target.open('rb') as stream:
        h = hashlib.sha256()
        while block := stream.read(1024*1024):
            h.update(block)
        check(h.hexdigest() == digest)


def history(raw, expected):
    rows = [line.split(b'\t') for line in raw.splitlines()]
    check(len(rows) == 20 and all(len(row) == 4 and row[0] == str(i).encode()
                                and row[1] == b'1' for i, row in enumerate(rows, 1)))
    check(sha(raw) == expected)


def image(tag, record):
    info = json.loads(run('docker', 'image', 'inspect', tag))[0]
    check(info['Id'] in (record['config_digest'], record['docker_image_id']))
    check((info['Os'], info['Architecture']) == ('linux', 'amd64'))
    return info['Id']


def transition(host):
    try:
        host.preflight()
    except (Exception, SystemExit):
        return 20
    try:
        host.activate()
        host.verify()
        return 0
    except (Exception, SystemExit):
        try:
            host.rollback()
            host.verify()
            return 30
        except (Exception, SystemExit):
            return 40


class Host:
    def __init__(self, operator, release, ticket):
        self.operator, self.release, self.ticket = operator, release, ticket
        self.directory = ROOT/'.local-secrets'/PROJECT
        self.project = Namespace(role='web', project=PROJECT, bootstrap=False, local=False)
        self.address = None
        self.ambiguous = False
        self.failed_id = None

    def database(self, sql):
        values = self.operator.ops.read_env(self.directory/'settings')
        check(values['DB_IP'] == '10.20.2.155' and values['HTTPS_BIND'] == '10.20.1.223')
        password = (self.directory/'mysql_db_password').read_text()
        return run('/usr/bin/mysql', '--no-defaults', '--protocol=TCP',
                  '--ssl-mode=VERIFY_IDENTITY', '--ssl-ca='+str(STATE/'db-ca.pem'),
                  '--connect-timeout=5', '--host='+values['DB_NAME'], '--user=qn_app',
                  '--database=queuenexus', '--batch', '--skip-column-names',
                  '--execute=START TRANSACTION READ ONLY; '+sql+'; ROLLBACK;',
                  env={**ENV, 'HOME': str(STATE), 'MYSQL_PWD': password}, timeout=12)

    def schema(self):
        raw = self.database('SELECT version,success,script,checksum FROM flyway_schema_history ORDER BY installed_rank')
        history(raw, self.ticket['history_sha256'])

    def snapshot(self):
        protected(self.directory, True)
        result = {}
        for path in sorted(self.directory.iterdir()):
            info = path.lstat()
            check(path.is_file() and not path.is_symlink() and stat.S_IMODE(info.st_mode) == 0o600)
            result[path.name] = (info.st_uid, info.st_gid, info.st_ino, sha(path.read_bytes()))
        return result

    def container(self, service, expected):
        c = json.loads(run('docker', 'inspect', '--type', 'container', PROJECT+'-'+service+'-1'))[0]
        labels = c['Config']['Labels']
        check(labels['com.docker.compose.project'] == PROJECT
              and labels['com.docker.compose.service'] == service and c['Image'] == expected)
        state = c['State']
        check(state['Running'] and not state['OOMKilled'] and not state['Restarting']
              and state['Health']['Status'] == 'healthy' and c['RestartCount'] == 0)
        return c

    def infrastructure(self):
        check(self.snapshot() == self.inputs)
        self.schema()
        ingress = self.container('ingress', self.nginx)
        check((ingress['Id'], ingress['State']['StartedAt']) == self.proxy)

    def steady(self):
        self.infrastructure()
        check(image(self.tag, self.record) == self.previous)
        check(image(self.previous, self.record) == self.previous)

    key = KEY

    def validate(self):
        validate_ticket(self.ticket, time.time(), self.key)

    def preflight(self):
        self.validate()
        security(protected(STATE/'summary.json', True).read_bytes(), self.ticket, self.release, time.time())
        for name in ('backup', 'review'):
            check(sha(protected(STATE/(name+'.receipt'), True).read_bytes()) == self.ticket[name+'_sha256'])
        protected(STATE/'db-ca.pem', True)
        self.inputs = self.snapshot()
        self.prefix, self.env, _ = self.operator.compose_context(self.project)
        run(*self.prefix, 'config', '--quiet', env=self.env)
        self.select_source()
        self.nginx = image(self.release['images']['nginx']['tag'], self.release['images']['nginx'])
        proxy = self.container('ingress', self.nginx)
        self.proxy = proxy['Id'], proxy['State']['StartedAt']
        app = self.container('app', self.expected)
        self.old = app['Id']
        self.config = app['Config']['Labels']['com.docker.compose.config-hash']
        expected_hash = run(*self.prefix, 'config', '--hash', 'app', env=self.env).split()
        check(expected_hash == [b'app', self.config.encode()])
        self.address = self.ip(app)
        self.steady()
        self.smoke()
        headroom(STATE, self.ticket['bytes'])
        storage = run('docker', 'info', '--format', '{{.DockerRootDir}}').decode().strip()
        check(storage == '/var/lib/docker')
        headroom(Path(storage), 0)
        self.prepare_archive()
        self.steady()
        self.validate()
        # Retain the exact running source independently before consuming authorization.
        self.anchor = 'queuenexus:rollback-'+self.old
        check(not run('docker', 'image', 'ls', '--quiet', self.anchor).strip())
        run('docker', 'image', 'tag', self.previous, self.anchor)
        check(image(self.anchor, self.record) == self.previous)
        with (STATE/'consumed.json').open('x') as stream:
            json.dump(self.ticket, stream)
            stream.flush()
            os.fsync(stream.fileno())

    def select_source(self):
        self.record = self.release['images']['app']
        self.tag = self.record['tag']
        check(self.env['QUEUENEXUS_APP_IMAGE'] == self.tag and not (STATE/'active-rc2.json').exists())
        self.previous = image(self.tag, self.record)
        self.expected = self.previous

    def prepare_archive(self):
        digest = self.release['downloads']['security_cleared_release_images']['archive_sha256']['app.tar']
        with tempfile.TemporaryDirectory(dir=STATE) as folder:
            archive = Path(folder)/'app.tar'
            fetch(self.ticket, archive, digest)
            check(self.operator_gate.config_digest(archive) == self.record['config_digest'])

    @staticmethod
    def ip(app):
        addr = app['NetworkSettings']['Networks'][PROJECT+'_ingress']['IPAddress']
        check(bool(addr))
        return addr

    def activate(self):
        self.steady()
        self.validate()
        self.recreate()

    def recreate(self):
        self.ambiguous = True
        try:
            run(*self.prefix, 'up', '--no-deps', '--no-build', '--pull', 'never',
                '--force-recreate', '-d', 'app', env=self.env, timeout=100)
        except subprocess.CalledProcessError:
            self.ambiguous = False
            raise
        self.ambiguous = False

    def rollback(self):
        # Never race an ambiguous in-flight Docker operation.
        check(not self.ambiguous)
        self.steady()
        check(image(self.anchor, self.record) == self.previous)
        # The sole allowed tag is still bound to the retained previous image.
        # A changed tag is a concurrent change; never overwrite it.
        self.recreate()

    def smoke(self):
        run('/usr/bin/python3', '-ISB', str(ROOT/'deploy/split/split.py'),
            'web', PROJECT, 'smoke', timeout=45)

    def verify(self):
        until = time.monotonic()+150
        while True:
            try:
                app = self.container('app', self.expected)
                check(app['Id'] not in (self.old, self.failed_id))
                self.failed_id = app['Id']
                break
            except ValueError:
                check(time.monotonic() < until)
                time.sleep(4)
        check(app['Config']['Labels']['com.docker.compose.config-hash'] == self.config)
        actual = self.ip(app)
        if self.address != actual:
            run('docker', 'exec', self.proxy[0], 'nginx', '-t')
            run('docker', 'exec', self.proxy[0], 'nginx', '-s', 'reload')
            self.address = actual
            time.sleep(3)
        self.smoke()
        self.steady()
        time.sleep(5)
        check(self.container('app', self.expected)['Id'] == app['Id'])
        self.steady()


class CandidateHost(Host):
    key = 'releases/rc2/app.tar'

    def __init__(self, operator, release, ticket, artifact, version, folder):
        super().__init__(operator, release, ticket)
        self.artifact = artifact
        raw = protected(STATE/'rc2.json', True).read_bytes()
        check(sha(raw) == ticket['manifest_sha256'] and version == ticket['version'])
        self.rc2 = json.loads(raw)
        artifact.validate(self.rc2)
        self.mode = ticket['mode']
        check(self.mode in ('deploy', 'drill', 'return') and self.rc2['bytes'] == ticket['bytes'])
        self.returning = self.mode == 'return'
        self.marker = STATE/'active-rc2.json'
        self.pending = STATE/'transition-pending'
        self.folder = folder
        self.recovering = False
        self.app_change_started = False

    def snapshot(self):
        result = super().snapshot()
        for path in (ROOT/'deploy/nginx').rglob('*'):
            if path.is_file():
                result[str(path.relative_to(ROOT))] = sha(protected(path).read_bytes())
        return result

    def schema(self):
        super().schema()
        rows = self.database("SELECT @@server_uuid,@@hostname,@@version; SHOW GLOBAL STATUS LIKE 'Uptime'").splitlines()
        check(len(rows) == 2 and len(rows[0].split(b'\t')) == 3)
        name, uptime = rows[1].split(b'\t')
        check(name == b'Uptime' and uptime.isdigit())
        boot = time.monotonic() - int(uptime)
        if not hasattr(self, 'db_identity'):
            self.db_identity, self.db_boot = rows[0], boot
        check(self.db_identity == rows[0] and abs(boot-self.db_boot) <= 5)

    def validate(self):
        super().validate()
        raw = protected(STATE/'rc2-summary.json', True).read_bytes()
        images = self.release['images'] | {'app': self.rc2}
        security(raw, self.ticket | {'summary_sha256': self.ticket['rc2_summary_sha256']},
                 {'images': images}, time.time())

    def select_source(self):
        check(not self.pending.exists())
        self.rc1 = self.release['images']['app']
        check(self.rc2['config_digest'] != self.rc1['config_digest'])
        self.rc1_id = image(self.rc1['tag'], self.rc1)
        self.tag, self.record = self.rc1['tag'], self.rc1
        if self.returning:
            check(protected(self.marker, True).read_text() == self.ticket['manifest_sha256'])
            self.tag, self.record = self.artifact.RC2_TAG, self.rc2
        else:
            check(not self.marker.exists())
        self.previous = self.expected = image(self.tag, self.record)
        check(self.env['QUEUENEXUS_APP_IMAGE'] == self.tag)

    def prepare_archive(self):
        archive = self.folder/'app.tar'
        # Allow simultaneous input, relabelled archive and Docker decompression/snapshot space.
        reserve = 2*self.rc2['bytes'] + 2*1024**3
        headroom(STATE, reserve)
        headroom(Path('/var/lib/docker'), reserve)
        # Account for the containerd image store on current Docker Engine installations.
        if Path('/var/lib/containerd').exists():
            headroom(Path('/var/lib/containerd'), reserve)
        fetch(self.ticket, archive, self.rc2['archive'])
        self.loadfile = self.folder/'load.tar'
        self.check_import_memory()
        self.artifact.inspect(archive, self.rc2, None if self.returning else self.loadfile)
        if not self.returning and run('docker','image','ls','--quiet',self.artifact.RC2_TAG).strip():
            image(self.artifact.RC2_TAG, self.rc2)

    @staticmethod
    def check_import_memory():
        memory = next(line for line in Path('/proc/meminfo').read_text().splitlines()
                      if line.startswith('MemAvailable:'))
        check(int(memory.split()[1]) >= 768*1024)

    def select_target(self, tag, record):
        self.expected = image(tag, record)
        self.env['QUEUENEXUS_APP_IMAGE'] = tag
        service, digest = run(*self.prefix, 'config', '--hash', 'app', env=self.env).decode().split()
        check(service == 'app' and re.fullmatch('[0-9a-f]{64}', digest))
        self.config = digest
        self.target = tag, record

    def activate(self):
        self.steady()
        self.validate()
        check(image(self.anchor, self.record) == self.previous)
        check(self.container('app', self.previous)['Id'] == self.old)
        os.link(STATE/'consumed.json', self.pending)
        if self.returning:
            self.select_target(self.rc1['tag'], self.rc1)
        else:
            self.check_import_memory()
            self.ambiguous = True
            run('docker','image','load','--input',str(self.loadfile),timeout=120)
            self.ambiguous = False
            self.steady()
            self.select_target(self.artifact.RC2_TAG, self.rc2)
        self.validate()
        self.app_change_started = True
        self.recreate()

    def rollback(self):
        check(not self.ambiguous and not self.returning and self.app_change_started)
        self.steady()
        check(image(self.anchor, self.rc1) == self.rc1_id)
        self.recovering = True
        self.select_target(self.rc1['tag'], self.rc1)
        self.recreate()

    def verify(self):
        super().verify()
        check(image(*self.target) == self.expected)
        check(image(self.rc1['tag'], self.rc1) == self.rc1_id)
        if self.mode == 'drill' and not self.recovering:
            print('RC2_HEALTH_VERIFIED_OWNER_DRILL', flush=True)
            raise ValueError('owner-armed synthetic rejection after RC2 health verification')
        if self.returning or (self.recovering and self.marker.exists()):
            check(protected(self.marker, True).read_text() == self.ticket['manifest_sha256'])
            self.marker.unlink()
        elif not self.recovering:
            # Publish only after verified health. Keep the CI32 tag intact for return.
            ready = self.folder/'active'
            ready.write_text(self.ticket['manifest_sha256'])
            os.link(ready, self.marker)
        self.pending.unlink()


def release_inputs(version, now):
    # Only the version travels over SSM. The owner review binds all independent evidence.
    raw = protected(STATE/'review.receipt', True).read_bytes()
    review = json.loads(raw)
    check(review['approved'] is True and review['issued'] <= now < review['expires'])
    check(review['mode'] in ('deploy','return','drill'))
    return dict(bucket=BUCKET, key=CandidateHost.key, project=PROJECT, version=version,
                mode=review['mode'], approved=True, issued=now, expires=min(now+1800,review['expires']),
                bytes=json.loads(protected(STATE/'rc2.json', True).read_bytes())['bytes'],
                review_sha256=sha(raw), **{k+'_sha256':review[k+'_sha256']
                for k in ('manifest','history','backup','summary','rc2_summary')})


def main():
    os.environ.clear()
    os.environ.update(ENV)
    check(os.geteuid() == 0 and len(sys.argv) == 3 and sys.argv[1] == 'rc2')
    os.umask(0o077)
    os.chdir(ROOT)
    for parent in (Path('/'), Path('/usr'), Path('/usr/local'), Path('/usr/local/sbin'),
                   Path('/opt'), ROOT, STATE.parent, STATE):
        protected(parent)
    protected(Path(__file__), True)
    protected(STATE, True)
    with lock(STATE):
        check(not (STATE/'armed.json').exists())
        ticket = release_inputs(sys.argv[2], int(time.time()))
        check(not (STATE/'consumed.json').exists())
        for directory in (ROOT/'deploy', ROOT/'evidence/07-ship', ROOT/'.local-secrets'):
            protected(directory)
        for directory in (ROOT/'deploy/split', ROOT/'deploy/nginx', ROOT/'deploy/nginx/snippets'):
            protected(directory)
            for f in directory.iterdir():
                protected(f)
        for name in ('deploy/ops.py','compose.production-keys.yaml','evidence'):
            protected(ROOT/name)
        sys.path.insert(0, str(ROOT/'deploy/split'))
        import split
        protected(ROOT/'deploy/security_gate.py')
        import security_gate
        check(sha(protected(split.MANIFEST).read_bytes()) == PIN)
        host = Host(split, json.loads(split.MANIFEST.read_bytes()), ticket)
        host.operator_gate = security_gate
        signal.signal(signal.SIGALRM, lambda *_: os._exit(40))
        signal.alarm(840)
        # Imports are installed by root alongside this verifier, never fetched by SSM.
        helpers = Path(__file__).resolve().parent
        protected(helpers/'rc2_artifact.py', True)
        sys.path.insert(0, str(helpers))
        import rc2_artifact
        attempted = False
        try:
            with tempfile.TemporaryDirectory(dir=STATE) as folder:
                candidate = CandidateHost(split, host.release, ticket, rc2_artifact, sys.argv[2], Path(folder))
                attempted = True
                return transition(candidate)
        except OSError:
            return 40 if attempted else 20


if __name__ == '__main__':
    try:
        status = main()
    except (Exception, SystemExit):
        status = 20
    print(RESULTS[status], flush=True)
    sys.exit(status)
