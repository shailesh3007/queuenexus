# Fresh synthetic project only. Execute from the repository top level with bash.
set -eu
. performance/sample.sh
test -z "$(docker ps -aq --filter label=com.docker.compose.project=qn532)"
test ! -e .env.qn532 && test ! -e "$w" || exit 1
test -z "$(docker ps -aq --filter name=qn532)"
test -z "$(docker volume ls -q --filter name=qn532)"
test -z "$(docker network ls -q --filter name=qn532)"
python3 -S - <<'PY'
import socket,ipaddress as ip,json,subprocess as sp
with socket.socket() as sock:
    sock.bind(('127.0.0.1',18532))
networks=sp.check_output(['docker','network','ls','-q'],text=True).split()
for n in json.loads(sp.check_output(['docker','network','inspect',*networks])):
    for cfg in n['IPAM']['Config'] or []:
        if 'Subnet' in cfg and ip.ip_network(cfg['Subnet']).overlaps(ip.ip_network('10.208.32.0/26')):
            raise SystemExit('Select non-overlapping IPAM ranges first')
PY
python3 -S deploy/prepare_synthetic.py .local-secrets/qn532
sed 's/qn52release/qn532/g;s/18498/18532/' .env.ci32.example > .env.qn532
cp performance/limits.yaml "$w/net.yaml"
ops validate
dc -f compose.bootstrap.yaml up -d --wait --wait-timeout 240 --pull never --no-build
ops smoke
