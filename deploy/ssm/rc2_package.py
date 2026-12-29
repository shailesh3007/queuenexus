"""Obtain one successful push-to-main CI package and verify it before S3 staging."""
import argparse
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
import rc2_artifact as artifact

REPO = 'shailesh3007/queuenexus'
API = f'repos/{REPO}/actions'
WORKFLOW = '.github/workflows/s00-ci.yml'


def api(endpoint):
    return json.loads(subprocess.check_output(['gh', 'api', endpoint]))


def check_source(run, jobs, commit, run_id):
    artifact.require(run['id'] == run_id and run['run_attempt'] == 1 and run['event'] == 'push'
                     and run['head_branch'] == 'main' and run['head_sha'] == commit
                     and run['path'] == WORKFLOW and run['status'] == 'completed'
                     and run['conclusion'] == 'success' and run['repository']['id'] == 1481787132
                     and run['head_repository']['id'] == 1481787132)
    required = {'verify','Exact-artifact release security (SD-04; blocks while unresolved)'}
    artifact.require({j['name'] for j in jobs if j['conclusion'] == 'success' and j['head_sha'] == commit
                      and j['run_id'] == run_id} >= required)


def package(run_id, commit, out):
    artifact.require(run_id > 0 and re.fullmatch('[0-9a-f]{40}', commit))
    out.mkdir(mode=0o700, exist_ok=False)
    url = f'{API}/runs/{run_id}'
    check_source(api(url), api(url+'/attempts/1/jobs')['jobs'], commit, run_id)
    item, = [a for a in api(url+'/artifacts')['artifacts'] if a['name']=='security-cleared-release-images']
    artifact.require(not item['expired'] and item['workflow_run']['head_sha'] == commit
                     and item['workflow_run']['id'] == run_id and 0 < item['size_in_bytes'] < 1024**3)
    bundle = out/'ci.zip'
    with bundle.open('xb') as output:
        subprocess.run(['gh','api',f"{API}/artifacts/{int(item['id'])}/zip"], stdout=output, check=True)
    digest = artifact.file_hash(bundle)
    artifact.require(item['digest'] == 'sha256:'+digest)
    raw = subprocess.check_output(['gh','api','-H','Accept: application/vnd.github.raw+json',
                                   f'repos/{REPO}/contents/src/main/resources/templates/tracking.html?ref={commit}'])
    with zipfile.ZipFile(bundle) as z:
        artifact.require(len(z.namelist()) == len(set(z.namelist())))
        summary = json.loads(z.read('summary.json'))
        ids = dict(row.split() for row in z.read('docker-image-ids.txt').decode().splitlines())
        hashes = {name: h for h,name in (row.split() for row in z.read('release-archives.sha256').decode().splitlines())}
        size = z.getinfo('app.tar').file_size
        artifact.require(0 < size <= artifact.MAX_ARCHIVE)
        with z.open('app.tar') as src, (out/'app.tar').open('xb') as dst:
            shutil.copyfileobj(src,dst)
    for report in summary['artifacts'].values():
        artifact.require(all(report['finding_rows'][s] == 0 for s in ('UNKNOWN','CRITICAL','HIGH')))
    record = dict(commit=commit, run=run_id, artifact=item['id'], zip=digest, bytes=size,
                  archive=hashes['app.tar'], docker_image_id=ids['app'],
                  config_digest=summary['artifacts']['app']['config_digest'], template=artifact.sha(raw))
    artifact.validate(record)
    artifact.inspect(out/'app.tar', record)
    (out/'rc2.json').write_bytes(artifact.canonical(record))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('run',type=int)
    parser.add_argument('commit')
    parser.add_argument('new_directory',type=Path)
    args = parser.parse_args()
    os.umask(0o077)
    package(args.run, args.commit, args.new_directory)
