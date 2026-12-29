"""The two-release contract. Inspect archives as data. Never extract archive paths."""
import hashlib
import io
import json
from pathlib import Path
import re
import tarfile
import zipfile

RC2_TAG = 'queuenexus:approved-rc2'
ORIGINAL = 'queuenexus:ci-release-assessment'
TEMPLATE = 'BOOT-INF/classes/templates/tracking.html'
OLD_TEMPLATE = '68be450b60e812fa87ae1a10d7b26aff592f5c6657f4aa7e8252950e2f8f84e2'
# Measured from the pinned RC1 JAR. Includes every migration, class and dependency.
OTHER_ENTRIES = '5b1eaef21b63948cb8666721e97592a159e2c795f163fab1055cfe3e06f2ba6a'
CONFIG = '655bc05c883a272c18bad2498b72ae58da03771a70d8312deceb9cfeaa3cc9da'
MAX_ARCHIVE = 256 * 1024**2
SHA = r'[0-9a-f]{64}'


def require(value):
    if not value:
        raise ValueError('RC2 artifact contract mismatch')


def sha(data):
    return hashlib.sha256(data).hexdigest()


def canonical(value):
    return json.dumps(value, sort_keys=True, separators=(',', ':')).encode()


def file_hash(path):
    with path.open('rb') as f:
        digest = hashlib.sha256()
        for block in iter(lambda: f.read(1024**2), b''):
            digest.update(block)
        return digest.hexdigest()


APPROVED_TEMPLATE = '381d7c93995b81827e3b4c9ff2e35b95d7c4b4800b274c0b806e05a5591465ce'

def validate(record):
    for key in ('archive', 'template', 'zip'):
        require(re.fullmatch(SHA, record[key]))
    require(record['template'] == APPROVED_TEMPLATE and record['template'] != OLD_TEMPLATE)
    for key in ('config_digest', 'docker_image_id'):
        require(re.fullmatch('sha256:'+SHA, record[key]))
    require(re.fullmatch('[0-9a-f]{40}', record['commit']))
    for key in ('run', 'artifact', 'bytes'):
        require(type(record[key]) is int and record[key] > 0)
    require(record['bytes'] <= MAX_ARCHIVE)


def check_jar(data, template):
    with zipfile.ZipFile(io.BytesIO(data)) as jar:
        items = [item for item in jar.infolist() if not item.is_dir()]
        require(len({i.filename for i in items}) == len(items))
        require(sum(i.file_size for i in items) <= 256 * 1024**2)
        entries = {i.filename: sha(jar.read(i)) for i in items}
    require(entries.pop(TEMPLATE) == template and sha(canonical(entries)) == OTHER_ENTRIES)


def inspect(source, record, destination=None):
    """Preserve exact OCI blobs. Change only the two outer tag indexes for safe load."""
    require(source.stat().st_size == record['bytes'] <= MAX_ARCHIVE and file_hash(source) == record['archive'])
    with tarfile.open(source, 'r:') as tar:
        entries = tar.getmembers()
        require(len({e.name for e in entries}) == len(entries))
        for e in entries:
            require((e.isdir() and e.name in ('blobs', 'blobs/sha256')) or
                    (e.isfile() and (e.name in ('index.json','manifest.json','oci-layout','repositories')
                                     or re.fullmatch('blobs/sha256/'+SHA, e.name))))
        def read(name):
            return tar.extractfile(name).read()
        def blob(digest):
            require(re.fullmatch('sha256:'+SHA, digest))
            data = read('blobs/sha256/'+digest[7:])
            require(sha(data) == digest[7:])
            return data
        manifest, = json.loads(read('manifest.json'))
        index = json.loads(read('index.json'))
        root, = index['manifests']
        require(manifest['RepoTags'] == [ORIGINAL] and root['digest'] == record['docker_image_id'])
        require(manifest['Config'] == 'blobs/sha256/'+record['config_digest'][7:])
        cfg = json.loads(blob(record['config_digest']))
        require((cfg['os'],cfg['architecture']) == ('linux','amd64') and sha(canonical(cfg['config'])) == CONFIG)
        runtime_layers = cfg['rootfs']['diff_ids'][:-1]
        require(sha(canonical(runtime_layers)) == 'dcd405b68817aedda459ee64ae635862d395f9c1473c5b65b6d5b19ec18d4733')
        descriptor = json.loads(blob(root['digest']))
        if 'manifests' in descriptor:
            platform, = [d for d in descriptor['manifests'] if d.get('platform') == {'architecture':'amd64','os':'linux'}]
            require(all(d == platform or d.get('annotations',{}).get('vnd.docker.reference.type') ==
                        'attestation-manifest' and d.get('platform',{}).get('os') == 'unknown'
                        for d in descriptor['manifests']))
            descriptor = json.loads(blob(platform['digest']))
        require(descriptor['config']['digest'] == record['config_digest'])
        layers = descriptor['layers']
        require(len(layers) == len(runtime_layers)+1)
        require(manifest['Layers'] == ['blobs/sha256/'+d['digest'][7:] for d in layers])
        with tarfile.open(fileobj=io.BytesIO(blob(layers[-1]['digest'])), mode='r|*') as layer:
            names = []
            for item in layer:
                names.append(item.name)
                if item.name == 'app' and item.isdir():
                    continue
                require(item.name == 'app/queuenexus.jar' and item.isfile() and item.size <= 128*1024**2)
                check_jar(layer.extractfile(item).read(), record['template'])
            require(names.count('app/queuenexus.jar') == 1 and len(names) <= 2)
        if destination is None:
            return
        # Both Docker archive readers see only the dedicated RC2 tag. Drop the optional legacy tag index.
        manifest['RepoTags'] = [RC2_TAG]
        root['annotations'] = {'io.containerd.image.name':'docker.io/library/'+RC2_TAG,
                               'org.opencontainers.image.ref.name':RC2_TAG.split(':')[1]}
        updates = {'manifest.json': canonical([manifest]), 'index.json': canonical(index)}
        with tarfile.open(destination, 'x:') as out:
            for item in entries:
                if item.name == 'repositories':
                    continue
                if item.name in updates:
                    data = updates[item.name]
                    item.size = len(data)
                    out.addfile(item, io.BytesIO(data))
                else:
                    out.addfile(item, tar.extractfile(item) if item.isfile() else None)
