"""Obtain one successful push-to-main CI package and verify it before S3 staging."""
import argparse
import hashlib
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


ZIP_BYTES = 515872321


def verify_item(item):
    artifact.require(item['id'] == artifact.PAIR['artifact'] and item['expired'] is False
                     and item['size_in_bytes'] == ZIP_BYTES
                     and item['digest'] == 'sha256:'+artifact.PAIR['zip'])


def package(run_id, commit, out, resume=None):
    artifact.require(run_id == artifact.PAIR['run'] and commit == artifact.PAIR['commit'])
    artifact.require(run_id > 0 and re.fullmatch('[0-9a-f]{40}', commit))
    out.mkdir(mode=0o700, exist_ok=False)
    url = f'{API}/runs/{run_id}'
    check_source(api(url), api(url+'/attempts/1/jobs')['jobs'], commit, run_id)
    item, = [a for a in api(url+'/artifacts')['artifacts'] if a['name']=='security-cleared-release-images']
    artifact.require(not item['expired'] and item['workflow_run']['head_sha'] == commit
                     and item['workflow_run']['id'] == run_id and 0 < item['size_in_bytes'] < 1024**3)
    verify_item(item)
    bundle = (resume or out)/'ci.zip'
    if resume is None:
        with bundle.open('xb') as output:
            subprocess.run(['gh','api',f"{API}/artifacts/{int(item['id'])}/zip"], stdout=output, check=True)
    artifact.require(bundle.is_file() and not bundle.is_symlink() and bundle.stat().st_size == item['size_in_bytes'])
    digest = artifact.file_hash(bundle)
    artifact.require(item['digest'] == 'sha256:'+digest)
    raw = subprocess.check_output(['gh','api','-H','Accept: application/vnd.github.raw+json',
                                   f'repos/{REPO}/contents/src/main/resources/templates/tracking.html?ref={commit}'])
    with zipfile.ZipFile(bundle) as z:
        artifact.require(len(z.namelist()) == len(set(z.namelist())))
        summary = json.loads(z.read('summary.json'))
        ids = dict(row.split() for row in z.read('docker-image-ids.txt').decode().splitlines())
        hashes = {name: h for h,name in (row.split() for row in z.read('release-archives.sha256').decode().splitlines())}
        artifact.require(set(hashes) == {'app.tar','mysql.tar','nginx.tar'})
        for name, expected in hashes.items():
            with z.open(name) as f:
                h = hashlib.sha256()
                for chunk in iter(lambda: f.read(1024**2), b''):
                    h.update(chunk)
                artifact.require(h.hexdigest() == expected)
        size = z.getinfo('app.tar').file_size
        artifact.require(0 < size <= artifact.MAX_ARCHIVE)
        archive = (resume or out)/'app.tar'
        if resume is None:
            with z.open('app.tar') as src, archive.open('xb') as dst:
                shutil.copyfileobj(src,dst)
        artifact.require(archive.is_file() and not archive.is_symlink())
    artifact.require(set(summary['artifacts']) == {'app','runtime','mysql','nginx'})
    for report in summary['artifacts'].values():
        artifact.require(all(report['finding_rows'][s] == 0 for s in ('UNKNOWN','CRITICAL','HIGH')))
    record = dict(commit=commit, run=run_id, artifact=item['id'], zip=digest, bytes=size,
                  archive=hashes['app.tar'], docker_image_id=ids['app'],
                  config_digest=summary['artifacts']['app']['config_digest'], template=artifact.sha(raw))
    artifact.validate(record)
    artifact.inspect(archive, record)
    with (out/'rc2.json').open('xb') as stream:
        stream.write(artifact.canonical(record))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('run',type=int)
    parser.add_argument('commit')
    parser.add_argument('new_directory',type=Path)
    parser.add_argument('--resume', type=Path, help='existing protected directory (read only)')
    args = parser.parse_args()
    os.umask(0o077)
    package(args.run, args.commit, args.new_directory, args.resume)
