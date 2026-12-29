"""Optional owner-only regression: pass private paths explicitly. No extraction or network."""
import gzip
import io
import json
from pathlib import Path
import sys
import tarfile
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parent))
import rc2_artifact as gate


class ReviewedPair(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.folder = Path(sys.argv[1])
        cls.rc = json.loads((cls.folder/'rc2.json').read_bytes())
        cls.archive = Path(sys.argv[2])

    def test_identity_and_tag_indexes(self):
        for field, value in gate.PAIR.items():
            with self.assertRaises(ValueError):
                gate.validate(self.rc | {field: str(value)+'0'})
        with tempfile.TemporaryDirectory(dir=self.folder) as tmp:
            dest = Path(tmp)/'load.tar'
            gate.inspect(self.archive,self.rc,dest)
            with tarfile.open(self.archive) as src, tarfile.open(dest) as dst:
                legacy, = json.load(dst.extractfile('manifest.json'))
                self.assertEqual(legacy['RepoTags'], [gate.RC2_TAG])
                root, = json.load(dst.extractfile('index.json'))['manifests']
                self.assertEqual(root['digest'], self.rc['docker_image_id'])
                self.assertEqual(root['annotations']['io.containerd.image.name'], 'docker.io/library/'+gate.RC2_TAG)
                for name in src.getnames():
                    if name.startswith('blobs/sha256/'):
                        self.assertEqual(src.extractfile(name).read(),dst.extractfile(name).read())

    def test_layers(self):
        with tarfile.open(self.archive) as t:
            def read(n):
                return t.extractfile('blobs/sha256/'+gate.BLOBS[n][7:]).read()
            for i in range(7):
                compressed = read(i)
                with self.assertRaises(ValueError):
                    gate.check_layer(compressed+b'x', i)
                if i < 5:
                    with self.assertRaises(ValueError):
                        gate.check_layer(read((i+1)%5), i)
            raw = gzip.decompress(read(5))
            gate.check_workdir(raw)
            with self.assertRaises(ValueError):
                gate.check_diff(raw+b'x',5)
            with tarfile.open(fileobj=io.BytesIO(raw)) as layer:
                directory, = layer.getmembers()
            for changes in (dict(uid=1),dict(gid=1),dict(mode=0o777),dict(mtime=directory.mtime+1),
                            dict(name='app/.wh.x'),dict(type=tarfile.SYMTYPE,linkname='x')):
                item = tarfile.TarInfo('app')
                item.type, item.mode, item.mtime = directory.type,directory.mode,directory.mtime
                for key,value in changes.items():
                    setattr(item,key,value)
                with self.assertRaises(ValueError):
                    gate.check_workdir(item.tobuf()+raw[512:])
            with self.assertRaises(ValueError):
                gate.check_workdir(raw[:512]*2+raw[1024:])

    def test_migrations_and_other_entries(self):
        with tarfile.open(self.archive) as t:
            with tarfile.open(fileobj=t.extractfile('blobs/sha256/'+gate.BLOBS[-1][7:]),mode='r|*') as layer:
                for item in layer:
                    if item.isfile():
                        jar=zipfile.ZipFile(io.BytesIO(layer.extractfile(item).read()))
        entries={n:gate.sha(jar.read(n)) for n in jar.namelist() if not n.endswith('/')}
        scripts=[n for n in entries if '/db/migration/' in n]
        self.assertEqual(len(scripts),20)
        for name in scripts+['extra.class',gate.TEMPLATE]:
            with self.assertRaises(ValueError):
                gate.check_entries(entries|{name:'0'*64},gate.APPROVED_TEMPLATE)


if __name__ == '__main__':
    unittest.main(argv=sys.argv[:1])
