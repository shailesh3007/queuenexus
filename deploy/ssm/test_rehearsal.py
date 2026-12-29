"""Offline only. No AWS credentials, Docker socket, live secrets or database."""
import base64
from datetime import datetime, timezone
import importlib.util
import json
from pathlib import Path
import subprocess
import tempfile
from unittest import TestCase, main
from unittest.mock import Mock, call, patch

HERE = Path(__file__).resolve().parent
spec = importlib.util.spec_from_file_location('ci32', HERE/'qn-ci32.py')
op = importlib.util.module_from_spec(spec)
spec.loader.exec_module(op)
MANIFEST = next((HERE.parents[1]/'evidence/07-ship').glob('*CI32*.json'))
RELEASE = json.loads(MANIFEST.read_text())
NOW = 1800000000


def timestamp(offset):
    return datetime.fromtimestamp(NOW+offset, timezone.utc).isoformat()


def report():
    return dict(policy='SD-04: unresolved Critical/High/Unknown block; no dispositions approved', scanner='Trivy 0.77.0',
                databases={k: dict(updated_at=timestamp(-300), next_update=timestamp(7200))
                           for k in ['db', 'java-db']},
                artifacts={k: dict(config_digest=v['config_digest'], scan_created_at=timestamp(-5),
                                   finding_rows=dict(LOW=1, MEDIUM=1, HIGH=0, CRITICAL=0, UNKNOWN=0))
                           for k, v in RELEASE['images'].items()})


def ticket():
    return dict(key=op.KEY, project=op.PROJECT, bucket=op.BUCKET, version='q.1-2_3',
                issued=NOW-10, expires=NOW+1200, approved=True, bytes=4,
                summary_sha256=op.sha(json.dumps(report()).encode()), history_sha256='a'*64,
                review_sha256='c'*64, backup_sha256='b'*64)


class Verification(TestCase):
    def test_scan_time_precision(self):
        self.assertEqual(op.stamp('2026-12-28T01:00:00.123456789Z'),
                         op.stamp('2026-12-28T06:30:00.123456+05:30'))
        with self.assertRaises(ValueError):
            op.stamp('2026-12-28T01:00:00')

    def test_command(self):
        doc = json.loads((HERE/'command.json').read_text())
        self.assertEqual(list(doc['parameters']), ['Release'])
        self.assertEqual(doc['parameters']['Release']['interpolationType'], 'ENV_VAR')
        self.assertEqual(len(doc['mainSteps']), 1)
        shell = '\n'.join(doc['mainSteps'][0]['inputs']['runCommand'])
        self.assertNotIn('{{', shell)
        subprocess.run(['bash','-n'], input=shell, text=True, check=True)
        for value in ['', 'ci32-rehearsal;id', '$(id)', '../app', 'ci32-rehearsal\n']:
            self.assertEqual(subprocess.run(['bash','-c',shell],
                                            env={'SSM_Release':value}).returncode, 20)

    def test_permissions(self):
        statements = json.loads((HERE/'github-policy.json').read_text())['Statement']
        send, poll = statements
        self.assertEqual(send['Action'], 'ssm:SendCommand')
        self.assertEqual(set(send['Resource']), {
            f'arn:aws:ssm:{op.REGION}:{op.ACCOUNT}:document/QueueNexus-Private-App-RC2',
            f'arn:aws:ec2:{op.REGION}:{op.ACCOUNT}:instance/{op.INSTANCE}'})
        self.assertEqual((poll['Action'], poll['Resource']), ('ssm:GetCommandInvocation','*'))
        self.assertEqual(poll['Condition']['StringEquals']['aws:RequestedRegion'],op.REGION)

    def test_paths_and_approval(self):
        self.assertEqual(op.sha(MANIFEST.read_bytes()), op.PIN)
        op.validate_ticket(ticket(), NOW)
        for change in [dict(key='../app.tar'),dict(key=op.KEY+';id'),dict(bucket='other'),
                       dict(version='null'),dict(version=''),dict(version='bad;id'),
                       dict(project='qn54demodb'),dict(expires=NOW),dict(approved=False)]:
            with self.assertRaises(ValueError):
                op.validate_ticket(ticket() | change, NOW)

    def test_fresh_exact_gate(self):
        raw = json.dumps(report()).encode()
        op.security(raw, ticket(), RELEASE, NOW)
        for problem in ('missing','stale','wrong digest','future','old scan','HIGH','CRITICAL','UNKNOWN'):
            evidence = report()
            app = evidence['artifacts']['app']
            if problem == 'missing':
                del evidence['artifacts']['runtime']
            elif problem == 'stale':
                evidence['databases']['db']['next_update'] = timestamp(-1)
            elif problem == 'wrong digest':
                app['config_digest'] = 'sha256:'+'a'*64
            elif problem == 'future':
                app['scan_created_at'] = timestamp(60)
            elif problem == 'old scan':
                app['scan_created_at'] = timestamp(-90000)
            else:
                app['finding_rows'][problem] = 1
            raw = json.dumps(evidence).encode()
            with self.assertRaises((ValueError, KeyError), msg=problem):
                op.security(raw,ticket() | dict(summary_sha256=op.sha(raw)),RELEASE,NOW)

    def test_download_guards(self):
        caller = dict(Account=op.ACCOUNT, Arn=f'arn:aws:sts::{op.ACCOUNT}:assumed-role/QueueNexus-App-EC2-Role/{op.INSTANCE}')
        meta = dict(VersionId=ticket()['version'], ContentLength=4, ServerSideEncryption='AES256',
                    ChecksumSHA256=base64.b64encode(bytes.fromhex(op.sha(b'test'))).decode())
        for diff, body in [({},b'test'),({'VersionId':'other'},b'test'),
                           ({'ContentLength':9},b'test'),({},b'evil'),({},b'short'),
                           ({'ChecksumSHA256':'other'},b'test'),({'ServerSideEncryption':'aws:kms'},b'test')]:
            with tempfile.TemporaryDirectory() as directory, patch.object(op,'aws',side_effect=[caller,meta|diff,meta]) as fake:
                path = Path(directory)/'app.tar'
                path.write_bytes(body)
                if diff or body!=b'test':
                    with self.assertRaises(ValueError):
                        op.fetch(ticket(),path,op.sha(b'test'))
                else:
                    op.fetch(ticket(),path,op.sha(body))
                    self.assertIn('--version-id='+ticket()['version'],fake.call_args.args)
                    self.assertIn(op.KEY,fake.call_args.args)
        with patch.object(op,'aws',return_value=caller|dict(Arn='wrong')) as fake:
            with self.assertRaises(ValueError):
                op.fetch(ticket(),Path('unused'),'0'*64)
            fake.assert_called_once()

    def test_ingress_resolution(self):
        host = op.Host(Mock(),RELEASE,ticket())
        host.old = 'prior'
        host.previous = host.expected = 'immutable'
        host.proxy = ('nginx-id','start')
        host.config = 'trusted'
        host.steady = Mock()
        host.smoke = Mock()
        for changed in (False, True):
            host.failed_id = None
            host.address = '10.0.0.1'
            app = {'Id':'fresh','Config':{'Labels':{'com.docker.compose.config-hash':'trusted'}}}
            host.container = Mock(return_value=app)
            host.ip = Mock(return_value='10.0.0.2' if changed else host.address)
            with patch.object(op,'run') as run, patch.object(op.time,'sleep'):
                host.verify()
                expected = [call('docker','exec','nginx-id','nginx','-t'),
                            call('docker','exec','nginx-id','nginx','-s','reload')] if changed else []
                self.assertEqual(run.mock_calls,expected)

    def test_timed_out_recreate_cannot_race_rollback(self):
        host = op.Host(Mock(),RELEASE,ticket())
        host.prefix = ['docker','compose']
        host.env = {}
        with patch.object(op,'run',side_effect=subprocess.TimeoutExpired('up',100)) as runner:
            with self.assertRaises(subprocess.TimeoutExpired):
                host.recreate()
            with self.assertRaises(ValueError):
                host.rollback()
            runner.assert_called_once()

    def test_image(self):
        record = RELEASE['images']['app']
        for key,value in [('Architecture','arm64'),('Id','unexpected'),('Os','windows')]:
            with patch.object(op,'run',return_value=json.dumps([{
                    'Id':record['config_digest'],'Os':'linux','Architecture':'amd64',key:value}])):
                with self.assertRaises(ValueError):
                    op.image(record['tag'], record)

    def test_disk_and_lock(self):
        with patch.object(op.shutil,'disk_usage',return_value=Mock(free=122,total=10000)):
            with self.assertRaises(ValueError):
                op.headroom(Path('.'),100)
        with tempfile.TemporaryDirectory() as d, op.lock(Path(d)):
            with self.assertRaises(BlockingIOError), op.lock(Path(d)):
                self.fail('accepted second operator')

    def test_schema(self):
        raw = b''.join(f'{i}\t1\tV{i}__fixture.sql\t1\n'.encode() for i in range(1,21))
        op.history(raw,op.sha(raw))
        for bad in [raw.splitlines(True)[0],raw.replace(b'20\t1',b'20\t0'),raw+b'21\t1\tx\t1\n']:
            with self.assertRaises(ValueError):
                op.history(bad,op.sha(bad))
        with self.assertRaises(ValueError):
            op.history(raw,b'0'*64)

    def test_transitions(self):
        for stage, status in [('pass',0), ('preflight',20), ('health',30), ('rollback',40),
                              ('unhealthy recovery',40)]:
            host = Mock()
            if stage == 'preflight':
                host.preflight.side_effect = ValueError()
            elif stage != 'pass':
                host.verify.side_effect = [ValueError(), ValueError() if status==40 else None]
                if stage == 'rollback':
                    host.rollback.side_effect = ValueError()
            self.assertEqual(op.transition(host),status)
            expected = [call.preflight()]
            if status != 20:
                expected += [call.activate(),call.verify()]
            if status in (30,40):
                expected.append(call.rollback())
                if stage != 'rollback':
                    expected.append(call.verify())
            self.assertEqual(host.mock_calls, expected)

    def test_roll_back_only_if_safe(self):
        host = op.Host(Mock(),RELEASE,ticket())
        host.previous = 'sha256:'+'c'*64
        host.anchor = 'retained'
        host.record = RELEASE['images']['app']
        host.steady = Mock()
        host.recreate = Mock()
        with patch.object(op,'image',return_value=host.previous):
            host.steady.side_effect = ValueError('drift')
            with self.assertRaises(ValueError):
                host.rollback()
            host.recreate.assert_not_called()
            host.steady.side_effect = None
            host.rollback()
            host.recreate.assert_called_once()

    def test_only_app(self):
        host = op.Host(Mock(),RELEASE,ticket())
        host.prefix = ['docker','compose']
        host.env = {}
        with patch.object(op,'run') as fake:
            host.recreate()
            self.assertEqual(fake.call_args.args, ('docker','compose','up','--no-deps','--no-build',
                                                    '--pull','never','--force-recreate','-d','app'))

if __name__ == '__main__':
    main()
