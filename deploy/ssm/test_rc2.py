"""Offline contract tests. No daemon, AWS access or deployment credentials."""
import base64
from contextlib import ExitStack
import io
import json
import os
from pathlib import Path
import subprocess
import sys
import tarfile
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import Mock, patch
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
import rc2_artifact as a
import rc2_dispatch as dispatch
import rc2_package as package
from test_rehearsal import HERE, RELEASE, NOW, op, ticket, report


def add(stream, name, data):
    entry = tarfile.TarInfo(name)
    entry.size = len(data)
    stream.addfile(entry, io.BytesIO(data))


def fixture(folder, migration=b'synthetic SQL', tag=a.ORIGINAL):
    jar = io.BytesIO()
    migration_name = 'BOOT-INF/classes/db/migration/V20__fixture.sql'
    with zipfile.ZipFile(jar, 'w') as z:
        z.writestr(a.TEMPLATE, 'approved')
        z.writestr(migration_name, migration)
    layer = io.BytesIO()
    with tarfile.open(fileobj=layer,mode='w') as t:
        add(t,'app/queuenexus.jar',jar.getvalue())
    blobs = {}
    def blob(data):
        key = a.sha(data)
        blobs['blobs/sha256/'+key] = data
        return {'digest':'sha256:'+key,'size':len(data)}
    # Seven layers, same immutable runtime DiffIDs used by the real contract.
    base = ['ca472aeda8330d3fdfe3dbe0fa070f826118b2973f0c4b5c0ff5330adc5dcca1',
            '75ef0d78b7c9cfc154d034d19d377bd45f0c8230fdd6199d8f194ec1b543ea48',
            '298d6d37aafd5ee11fb4f457a5c7458a4b9130732507530fe41a3dbb63ef79fe',
            'ee885324e018177bacc9e5e9c051d44b3d2524bd17bd22bd1e892edbe793acff',
            '4ba9be543e05a4db804a4f219e9260a2123ddee8cb02f2dd90aebfea575c7245',
            '51cc880cba71357be3ade77527c7c2ee8d117fe1a95e891fd59fd66af072c807']
    cfg = {'os':'linux','architecture':'amd64','config':{},
           'rootfs':{'diff_ids':['sha256:'+v for v in base+[a.sha(layer.getvalue())]]}}
    config = blob(a.canonical(cfg))
    layers = [blob(b'fixture base')]*6+[blob(layer.getvalue())]
    descriptor = blob(a.canonical(dict(config=config,layers=layers)))
    legacy = [dict(RepoTags=[tag],Config='blobs/sha256/'+config['digest'][7:],
                   Layers=['blobs/sha256/'+d['digest'][7:] for d in layers])]
    source = folder/'app.tar'
    with tarfile.open(source,'w') as t:
        for name,data in blobs.items():
            add(t,name,data)
        add(t,'index.json',a.canonical({'manifests':[descriptor]}))
        add(t,'manifest.json',a.canonical(legacy))
    record = dict(commit='a'*40, run=123, artifact=456, bytes=source.stat().st_size,
                  archive=a.file_hash(source), template=a.sha(b'approved'),zip='b'*64,
                  config_digest=config['digest'],docker_image_id=descriptor['digest'])
    return source, record, migration_name


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        self.assertEqual(a.sha((HERE.parents[1]/'src/main/resources/templates/tracking.html').read_bytes()), a.APPROVED_TEMPLATE)
        self.stack = ExitStack()
        self.stack.enter_context(patch.object(a,'APPROVED_TEMPLATE',a.sha(b'approved')))
        self.addCleanup(self.stack.close)
        self.folder = Path(self.stack.enter_context(TemporaryDirectory()))
        self.source, self.record, migration = fixture(self.folder)
        self.stack.enter_context(patch.object(a,'PAIR',self.record))
        self.stack.enter_context(patch.object(a,'CONFIG',a.sha(a.canonical({}))))
        self.stack.enter_context(patch.object(a,'OTHER_ENTRIES',a.sha(a.canonical({migration:a.sha(b'synthetic SQL')}))))

    def test_non_pair_and_migration(self):
        for record in (self.record, self.record|{'template':'f'*64}, self.record|{'archive':'f'*64},
                       self.record|{'config_digest':'sha256:'+'e'*64}):
            with self.assertRaises(ValueError):
                a.inspect(self.source,record)
        for migration in (b'synthetic SQL', b'changed'):
            jar = io.BytesIO()
            with zipfile.ZipFile(jar,'w') as z:
                z.writestr(a.TEMPLATE, 'approved')
                z.writestr('BOOT-INF/classes/db/migration/V20__fixture.sql',migration)
            if migration == b'changed':
                with self.assertRaises(ValueError):
                    a.check_jar(jar.getvalue(),a.APPROVED_TEMPLATE)
            else:
                a.check_jar(jar.getvalue(),a.APPROVED_TEMPLATE)
        with self.assertRaises(ValueError):
            a.validate(self.record|dict(template=a.OLD_TEMPLATE))

    def test_ci_provenance(self):
        commit=self.record['commit']
        run=dict(id=123,run_attempt=1,event='push',head_branch='main',head_sha=commit,path=package.WORKFLOW,
                 status='completed',conclusion='success',repository={'id':1481787132},head_repository={'id':1481787132})
        jobs = [dict(name=n,conclusion='success',run_id=123,head_sha=commit) for n in
                ('verify','Exact-artifact release security (SD-04; blocks while unresolved)')]
        package.check_source(run,jobs,commit,123)
        for changes in (dict(event='pull_request'),dict(run_attempt=2),dict(head_sha='c'*40),
                        dict(head_repository={'id':1}),dict(path='.github/workflows/other.yml')):
            with self.assertRaises(ValueError):
                package.check_source(run|changes,jobs,commit,123)
        with self.assertRaises(ValueError):
            package.check_source(run,jobs[:1],commit,123)

    def test_package_download_digest_and_archive(self):
        ci = self.folder/'release.zip'
        with zipfile.ZipFile(ci,'w') as z:
            z.write(self.source,'app.tar')
            r = report()
            r['artifacts']['app']['config_digest'] = self.record['config_digest']
            z.writestr('summary.json',json.dumps(r))
            z.writestr('release-archives.sha256',self.record['archive']+'  app.tar\n'+''.join(a.sha(b'synthetic')+'  '+n+'.tar\n' for n in ('mysql','nginx')))
            z.writestr('docker-image-ids.txt','app '+self.record['docker_image_id']+'\n')
            for extra in ('mysql.tar','nginx.tar'):
                z.writestr(extra,b'synthetic')
        item=dict(name='security-cleared-release-images',id=456,expired=False,size_in_bytes=ci.stat().st_size,
                  workflow_run={'id':123,'head_sha':self.record['commit']},digest='sha256:'+a.file_hash(ci))
        self.record['zip'] = a.file_hash(ci)
        self.stack.enter_context(patch.object(package,'ZIP_BYTES',ci.stat().st_size))
        for bad in (dict(expired=True), dict(id=457), dict(size_in_bytes=1), dict(digest='sha256:'+'0'*64)):
            with self.assertRaises(ValueError):
                package.verify_item(item|bad)
        for valid in (False, True):
            out = self.folder/str(valid)
            picked = item if valid else item|dict(digest='sha256:'+'0'*64)
            with patch.object(package,'api',side_effect=[{},dict(jobs=[]),dict(artifacts=[picked])]), \
                 patch.object(package,'check_source'), patch.object(package.subprocess,'check_output',return_value=b'approved'), \
                 patch.object(package.subprocess,'run',side_effect=lambda *_,stdout,**kw: stdout.write(ci.read_bytes())):
                if valid:
                    with patch.object(a,'inspect') as inspect:
                        package.package(123,self.record['commit'],out)
                    inspect.assert_called_once()
                    self.assertEqual(json.loads((out/'rc2.json').read_bytes())['zip'],a.file_hash(ci))
                else:
                    with self.assertRaises(ValueError):
                        package.package(123,self.record['commit'],out)
                    self.assertFalse((out/'rc2.json').exists())

    def make_host(self,mode):
        raw=a.canonical(self.record)
        (self.folder/'rc2.json').write_bytes(raw)
        approval=ticket()|dict(mode=mode,key=op.CandidateHost.key,bytes=self.record['bytes'],manifest_sha256=a.sha(raw))
        return op.CandidateHost(Mock(),RELEASE,approval,a,approval['version'],self.folder)

    def test_host_independent_version_and_manifest(self):
        with patch.object(op,'STATE',self.folder),patch.object(op,'protected',side_effect=lambda p,*_:p):
            host=self.make_host('deploy')
            for key,value in [('version','different'),('manifest_sha256','c'*64),('mode','shell')]:
                with self.assertRaises(ValueError):
                    op.CandidateHost(Mock(),RELEASE,host.ticket|{key:value},a,host.ticket['version'],self.folder)

    def test_host_deploy_drill_and_explicit_return(self):
        with patch.object(op,'STATE',self.folder),patch.object(op,'protected',side_effect=lambda p,*_:p):
            for mode in ('drill','deploy','return'):
                host=self.make_host(mode)
                (self.folder/'consumed.json').write_text('{}')
                host.check_import_memory = Mock()
                host.rc1=RELEASE['images']['app']
                host.rc1_id=host.rc1['config_digest']
                host.tag,host.record=(a.RC2_TAG,self.record) if mode=='return' else (host.rc1['tag'],host.rc1)
                host.previous=host.record['config_digest']
                host.env={};host.prefix=['docker','compose'];host.loadfile=self.source
                host.old='old';host.anchor='anchor';host.preflight=Mock();host.steady=Mock();host.validate=Mock()
                host.container=Mock(return_value={'Id':'old'})
                starts=[]
                host.recreate=lambda: starts.append(host.env['QUEUENEXUS_APP_IMAGE'])
                def docker(*args,**_):
                    return b'app '+b'f'*64 if '--hash' in args else b''
                with patch.object(op,'image',side_effect=lambda t,r:r['config_digest']),patch.object(op,'run',side_effect=docker), \
                     patch.object(op.Host,'verify') as healthy:
                    self.assertEqual(op.transition(host),30 if mode=='drill' else 0)
                    expected=[a.RC2_TAG,host.rc1['tag']] if mode=='drill' else [host.rc1['tag'] if mode=='return' else a.RC2_TAG]
                    self.assertEqual(starts,expected)
                    self.assertEqual(healthy.call_count,len(expected))
                    self.assertEqual(host.marker.exists(),mode=='deploy')
                    self.assertFalse(host.pending.exists())

    def test_both_security_sets_required(self):
        with patch.object(op,'STATE',self.folder),patch.object(op,'protected',side_effect=lambda p,*_:p),patch.object(op.time,'time',return_value=NOW):
            host=self.make_host('drill')
            for good in (False,True):
                rows=report()
                if good:
                    rows['artifacts']['app']['config_digest']=self.record['config_digest']
                data=json.dumps(rows).encode()
                (self.folder/'rc2-summary.json').write_bytes(data)
                host.ticket['rc2_summary_sha256']=a.sha(data)
                if good:
                    host.validate()
                else:
                    with self.assertRaises(ValueError):
                        host.validate()

    def test_import_headroom_and_ambiguous_load(self):
        with patch.object(op,'STATE',self.folder),patch.object(op,'protected',side_effect=lambda p,*_:p):
            host=self.make_host('deploy')
            with patch.object(op,'headroom',side_effect=ValueError()),patch.object(op,'fetch') as get:
                with self.assertRaises(ValueError):
                    host.prepare_archive()
                get.assert_not_called()
            host.preflight=Mock();host.steady=Mock();host.validate=Mock();host.anchor='retained'
            host.record=RELEASE['images']['app'];host.previous='rc1';host.old='old'
            host.container=Mock(return_value={'Id':'old'})
            host.check_import_memory=Mock();host.loadfile=self.source
            (self.folder/'consumed.json').write_text('{}')
            host.recreate=Mock()
            with patch.object(op,'image',return_value='rc1'),patch.object(op,'run',side_effect=subprocess.TimeoutExpired('load',120)):
                self.assertEqual(op.transition(host),40)
                host.recreate.assert_not_called()
                self.assertTrue(host.pending.exists())

    def test_db_preservation(self):
        host = object.__new__(op.CandidateHost)
        host.database=Mock(side_effect=[b'uuid\thost\t8.4\nUptime\t300\n',b'uuid\thost\t8.4\nUptime\t1\n'])
        with patch.object(op.Host,'schema'),patch.object(op.time,'monotonic',return_value=2000):
            host.schema()
            with self.assertRaises(ValueError):
                host.schema()

    def test_local_review(self):
        review = dict(approved=True, mode='deploy', issued=100, expires=1700,
                      **{key+'_sha256':'a'*64 for key in ('manifest','history','backup','summary','rc2_summary')})
        (self.folder/'rc2.json').write_bytes(a.canonical(self.record))
        with patch.object(op,'STATE',self.folder),patch.object(op,'protected',side_effect=lambda path,*_:path):
            for changes in ({},dict(approved=False),dict(expires=150),dict(mode='shell')):
                (self.folder/'review.receipt').write_bytes(a.canonical(review|changes))
                if changes:
                    with self.assertRaises(ValueError):
                        op.release_inputs('v1',200)
                else:
                    ticket = op.release_inputs('v1',200)
                    op.validate_ticket(ticket,200,op.CandidateHost.key)
                    self.assertEqual(ticket['expires'],1700)

    def test_dispatch_boundaries(self):
        self.stack.enter_context(patch.object(a,"PAIR",self.record))
        root=self.folder/'qnrc2';root.mkdir()
        raw=a.canonical(self.record);(root/'rc2.json').write_bytes(raw)
        env=dict(RUNNER_TEMP=str(self.folder),MANIFEST_PIN=a.sha(raw),GITHUB_RUN_ID='42',GITHUB_RUN_ATTEMPT='1',
                 DOCUMENT_PIN='b'*64,OBJECT_VERSION='v1')
        sts=dict(Account=dispatch.ACCOUNT,Arn=f'arn:aws:sts::{dispatch.ACCOUNT}:assumed-role/QueueNexus-GitHub-Deploy-Role/qn-release-42-1')
        obj=dict(VersionId='v1',ContentLength=self.record['bytes'],ServerSideEncryption='AES256',
                 ChecksumSHA256=base64.b64encode(bytes.fromhex(self.record['archive'])).decode())
        cmd='aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee'
        done=dict(Status='Success',ResponseCode=0,CommandId=cmd,InstanceId=dispatch.INSTANCE,
                  DocumentName=dispatch.DOCUMENT,StandardOutputContent='DEPLOYMENT_SUCCESS\n')
        for phase, replies, ok in [('release',[sts,obj,obj,dict(Command={'CommandId':cmd}),done],True),('stage',[sts,obj,obj],True),('stage',[sts|dict(Account='wrong')],False),
                                   ('invoke',[sts,obj|dict(VersionId='old')],False),
                                   ('invoke',[sts,obj,dict(Command={'CommandId':cmd}),{},done],True),
                                   ('invoke',[sts,obj,dict(Command={'CommandId':cmd}),done|dict(Status='Failed',ResponseCode=30)],False)]:
            with patch.object(dispatch,'aws',side_effect=replies) as calls,patch.object(dispatch.time,'sleep'),patch('builtins.print'):
                if ok:
                    dispatch.execute(env|dict(PHASE=phase,OBJECT_VERSION="" if phase in ("stage","release") else "v1"))
                else:
                    with self.assertRaises(ValueError):
                        dispatch.execute(env|dict(PHASE=phase,OBJECT_VERSION="" if phase in ("stage","release") else "v1"))
                self.assertEqual(calls.call_count,len(replies))
                for c in calls.call_args_list:
                    if 'put-object' in c.args:
                        self.assertIn('--if-none-match',c.args)
                    if 'send-command' in c.args:
                        self.assertIn(dispatch.INSTANCE,c.args)
                        self.assertIn(env['DOCUMENT_PIN'],c.args)

    def test_document_arguments(self):
        doc=json.loads((HERE/'command-rc2.json').read_bytes())
        shell='\n'.join(doc['mainSteps'][0]['inputs']['runCommand'])
        self.assertNotIn('{{',shell)
        subprocess.run(['sh','-n'],input=shell,text=True,check=True)
        for selector in ('', 'ci32-rehearsal', 'unapproved'):
            self.assertEqual(subprocess.run(['sh','-c',shell],env={'SSM_Release':selector}).returncode,20)


if __name__ == '__main__':
    unittest.main()
