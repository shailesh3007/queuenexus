"""Protected workflow steps. Stage once or invoke one owner-armed exact object version."""
import base64
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import time

sys.path.insert(0, str(Path(__file__).resolve().parent))
import rc2_artifact as artifact

ACCOUNT = '889286808064'
INSTANCE = 'i-09b37246d73d250de'
DOCUMENT = 'QueueNexus-Private-App-RC2'
TARGET = ['--bucket','queuenexus-release-artifacts-mumbai','--key','releases/rc2/app.tar',
          '--expected-bucket-owner', ACCOUNT]


def aws(service, operation, *args):
    out = subprocess.run(['aws',service,operation,'--region','ap-south-1','--output','json',
                          '--no-cli-pager',*args],capture_output=True,timeout=120)
    if out.returncode:
        if operation == 'get-command-invocation' and b'(InvocationDoesNotExist)' in out.stderr:
            return {}
        raise ValueError(operation+' failed')
    return json.loads(out.stdout)


def verify_version(value):
    artifact.require(isinstance(value,str) and value.lower() != 'null'
                     and re.fullmatch('[A-Za-z0-9._~+/=-]{1,1024}', value))


def execute(env):
    folder = Path(env['RUNNER_TEMP'])/'qnrc2'
    raw = (folder/'rc2.json').read_bytes()
    artifact.require(artifact.sha(raw) == env['MANIFEST_PIN'])
    rc = json.loads(raw)
    artifact.validate(rc)
    identity = aws('sts','get-caller-identity')
    session = 'qn-release-'+env['GITHUB_RUN_ID']+'-'+env['GITHUB_RUN_ATTEMPT']
    artifact.require(identity['Account'] == ACCOUNT and identity['Arn'] ==
                     f'arn:aws:sts::{ACCOUNT}:assumed-role/QueueNexus-GitHub-Deploy-Role/{session}')
    checksum = base64.b64encode(bytes.fromhex(rc['archive'])).decode()
    if env['PHASE'] in ('stage','release') and not env.get('OBJECT_VERSION'):
        result = aws('s3api','put-object',*TARGET,'--body',str(folder/'app.tar'),
                     '--server-side-encryption','AES256','--if-none-match','*',
                     '--checksum-algorithm','SHA256','--checksum-sha256',checksum)
        version = result['VersionId']
        verify_version(version)
        artifact.require(result['ChecksumSHA256'] == checksum and result['ServerSideEncryption'] == 'AES256')
    else:
        artifact.require(env['PHASE'] in ('invoke','release'))
        version = env['OBJECT_VERSION']
        verify_version(version)
    head = aws('s3api','head-object',*TARGET,'--version-id='+version,'--checksum-mode','ENABLED')
    artifact.require(head['VersionId'] == version and head['ContentLength'] == rc['bytes'] and
                     head['ServerSideEncryption'] == 'AES256' and head['ChecksumSHA256'] == checksum)
    print('Verified RC2 object version',version,'commit',rc['commit'],'archive',rc['archive'],flush=True)
    if env['PHASE'] == 'stage':
        return
    pin = env['DOCUMENT_PIN']
    artifact.require(re.fullmatch(artifact.SHA,pin))
    command = aws('ssm','send-command','--document-name',DOCUMENT,'--document-version','1',
                  '--document-hash',pin,'--document-hash-type','Sha256','--instance-ids',INSTANCE,
                  '--parameters',json.dumps({'Release':['rc2-approved'],'Version':[version]}),
                  '--timeout-seconds','60','--max-errors','0','--max-concurrency','1')['Command']['CommandId']
    artifact.require(re.fullmatch('[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}',command))
    print('Command',command,flush=True)
    deadline = time.monotonic()+990
    while time.monotonic() < deadline:
        result = aws('ssm','get-command-invocation','--command-id',command,'--instance-id',INSTANCE)
        status = result.get('Status')
        if status not in (None,'Pending','InProgress','Delayed','Cancelling'):
            code = result.get('ResponseCode')
            print('SSM status',status,'response',code)
            if (status == 'Failed' and code == 30 and result.get('CommandId') == command
                    and result.get('InstanceId') == INSTANCE and result.get('DocumentName') == DOCUMENT
                    and result.get('StandardOutputContent','').splitlines() ==
                    ['RC2_HEALTH_VERIFIED_OWNER_DRILL', 'DEPLOYMENT_FAILED_ROLLBACK_VERIFIED']):
                print('Owner drill reached healthy RC2 and verified recovery to RC1.',flush=True)
            artifact.require(status == 'Success' and code == 0 and result['CommandId'] == command
                             and result['InstanceId'] == INSTANCE and result['DocumentName'] == DOCUMENT
                             and result['StandardOutputContent'].strip() == 'DEPLOYMENT_SUCCESS')
            return
        time.sleep(6)
    raise ValueError('Final status unknown. Review the original invocation before any further action.')


if __name__ == '__main__':
    execute(os.environ)
