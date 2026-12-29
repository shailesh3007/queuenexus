"""The two-release contract. Inspect archives as data. Never extract archive paths."""
import gzip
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

# Owner-approved 55.5 pair only. RC1's fingerprint remains the reference.
PAIR = {
    "commit": "eefef8459bb2ee20167d33765d848048f3b8f55e",
    "run": 52581354586,
    "artifact": 18170477886,
    "zip": "d8312f7bc975a53a8f45720f31113c9ac6d179a78bdb591503eec01b734be06c",
    "archive": "723de8ccc94cb38121f9867958fbb3f94975a67ac3fc5a888ab56e9d16ac2d83",
    "bytes": 164437504,
    "docker_image_id": "sha256:5a9107d6abe8eceaee4e33ccb8efe1d9fa372fb0582480df456c891e9ea3f226",
    "config_digest": "sha256:79bcc3e736ecba74b719f81ad79ce0633264d6f91d7a13e9d6be24e842bbf83d"
}
PLATFORM = "sha256:89900ac76816b2515c6c852b466f5ebaba6213057e744b8bba13460244490f14"
BLOBS = [
    "sha256:c9d5474fbbdf42c1b4618ae53b4ed8653f0d60cf1e3bc0f062290a0c717df00a",
    "sha256:e40fca5c445e00d31395e0734b74f65311b38726846a9ebbabb071d22317edd5",
    "sha256:180dc489298bc69dc4972232d9327f7585bf9b9dd30bdf4cdc847281c0926d02",
    "sha256:8f5d8850727d06151c9a4f90838f58070c6a47690d26bdc6c4f165b47ff5f0b9",
    "sha256:a63d201360105f046511a35ad063d87ecbd3b36d0af8146057da019c37e5d5c5",
    "sha256:3eedbf8372caa803c69fc5427a4ea41701abd4e63d16a0811c3056b180d057e0",
    "sha256:db33f2867add5f20e8562eac494c40186c0e6349ebba4f75d5332434b1a5397b"
]
DIFF_IDS = [
    "sha256:ca472aeda8330d3fdfe3dbe0fa070f826118b2973f0c4b5c0ff5330adc5dcca1",
    "sha256:75ef0d78b7c9cfc154d034d19d377bd45f0c8230fdd6199d8f194ec1b543ea48",
    "sha256:298d6d37aafd5ee11fb4f457a5c7458a4b9130732507530fe41a3dbb63ef79fe",
    "sha256:ee885324e018177bacc9e5e9c051d44b3d2524bd17bd22bd1e892edbe793acff",
    "sha256:4ba9be543e05a4db804a4f219e9260a2123ddee8cb02f2dd90aebfea575c7245",
    "sha256:93ae11c6c4c0bdba5509e18f23605bd461a8697efe38f2d3039198318efa33b5",
    "sha256:7209cf5496a20358d84138b28b6c20c01d2ee605149f9167ff577eafe3c4ee43"
]


def validate(record):
    require(all(record[k] == v for k, v in PAIR.items()))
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

    check_entries(entries, template)


def check_entries(entries, template):
    require(entries.pop(TEMPLATE) == template and sha(canonical(entries)) == OTHER_ENTRIES)


def check_diff(data, index):
    require('sha256:'+sha(data) == DIFF_IDS[index])


def check_layer(compressed, index):
    require('sha256:'+sha(compressed) == BLOBS[index])
    data = gzip.decompress(compressed)
    check_diff(data, index)
    return data


def directory(item, timestamp):
    require(item.name == 'app' and item.type == tarfile.DIRTYPE and not item.pax_headers
            and not item.linkname and (item.mode,item.uid,item.gid,item.size,item.mtime)
            == (0o755,0,0,0,timestamp))


def check_workdir(data):
    require(len(data) == 1536 and not any(data[512:]))
    with tarfile.open(fileobj=io.BytesIO(data), mode='r:') as layer:
        item, = layer.getmembers()
        directory(item, 1798567753)
        require(item.offset_data == 512)
    # Exact RC1 header and padding outside the two fields identified in 55.4.
    require(sha(data[:136]+data[156:]) == 'e9cda41cf280d6d0c53a389be61979eaa058d107788cd4681dafe9fe47a6da68')
    require('sha256:'+sha(data) == DIFF_IDS[5])


def check_application(data, template):
    with tarfile.open(fileobj=io.BytesIO(data), mode='r:') as layer:
        app, jar = layer.getmembers()
        directory(app, 1798567781)
        require(jar.name == 'app/queuenexus.jar' and jar.type == tarfile.REGTYPE
                and not jar.linkname and not jar.pax_headers and jar.offset_data == 1024
                and (jar.uid,jar.gid,jar.mode,jar.size,jar.mtime) == (10001,10001,0o644,73007534,1796342400))
        require(not any(data[jar.offset_data+jar.size:]))
        raw = layer.extractfile(jar).read()
        require(sha(raw) == 'ae88a0680f70434f0e350e9402129a8fce97798e343ea1033367c1938853be17')
        check_jar(raw, template)


def inspect(source, record, destination=None):
    """Preserve exact OCI blobs. Change only the two outer tag indexes for safe load."""
    validate(record)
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
        require(cfg['rootfs']['diff_ids'] == DIFF_IDS)
        # Reconstruct the original list with ONLY the authenticated CI32 WORKDIR ID.
        baseline = DIFF_IDS[:5] + ['sha256:51cc880cba71357be3ade77527c7c2ee8d117fe1a95e891fd59fd66af072c807']
        require(sha(canonical(baseline)) == 'dcd405b68817aedda459ee64ae635862d395f9c1473c5b65b6d5b19ec18d4733')

        def verified(desc):
            data = blob(desc['digest'])
            require(len(data) == desc['size'])
            return data

        platform, proof = json.loads(verified(root))['manifests']
        require(platform['digest'] == PLATFORM and platform['platform'] == {'architecture':'amd64','os':'linux'})
        require(proof['annotations']['vnd.docker.reference.digest'] == PLATFORM and
                proof['annotations']['vnd.docker.reference.type'] == 'attestation-manifest')
        attestation = json.loads(verified(proof))
        for entry in [attestation['config'], *attestation['layers']]:
            verified(entry)
        descriptor = json.loads(verified(platform))
        require(descriptor['config']['digest'] == record['config_digest'])
        verified(descriptor['config'])
        layers = descriptor['layers']
        require([d['digest'] for d in layers] == BLOBS)
        require(manifest['Layers'] == ['blobs/sha256/'+d[7:] for d in BLOBS])
        for n, desc in enumerate(layers):
            require(desc['mediaType'] == 'application/vnd.oci.image.layer.v1.tar+gzip')
            payload = gzip.decompress(verified(desc))
            require(sha(payload) == DIFF_IDS[n][7:])
            if n == 5:
                check_workdir(payload)
            elif n == 6:
                check_application(payload, record['template'])
            del payload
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
