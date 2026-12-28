# Private rehearsal · Mumbai · Prompt 54.2

Execution worksheet only. The [owner choices](../../evidence/03-build/SAAS_OWNER_DECISIONS.md) SA-D142–155 supersede the [options and former 16+20 estimate](AWS_DEPLOYMENT_PLAN.md). This sheet controls B preparation only. No provisioning, spending, upgrading, traffic or binary distribution approval. Use Bash with set -euo pipefail, umask 077, no tracing. Read each stop condition before executing. Never paste values into evidence.

**Approved configuration, launch on hold.** Apply the [disk checks](#storage-checks) at each milestone. The [operational policy](#operational-retention-policy) is approved. Its example configuration still requires verification. Spending, each risk disposition and public access remain separate owner gates.

## 0 · Owner, before spending

1. Billing → Free Tier and Credits. Confirm Free plan, days remaining, service eligibility, actual unused balance, expiry and excluded charges. Check Mumbai EC2 On-Demand Linux shared-tenancy x86 t3.small price per hour, two instances plus temporary recovery quota, same AZ capacity, two 20 GiB gp3 roots, default 3000 IOPS/125 MB/s, encrypted with aws/ebs. Check Elastic IP quota, taxes and currency, data in/out including updates, cross-AZ and off-host backup, metrics, DNS, recovery hours, residual EBS and prior charges. Confirm Free plan supports each operation. No auto upgrade, support subscription, added Marketplace AMI, snapshots, load balancer, NAT gateway, VPC endpoints, hosted zone or managed secrets service. If unsupported stop.
2. **Approved SA-D152–155.** Two t3.small hosts, encrypted gp3 15 GiB web and 20 GiB DB. Use 1.12 × (H × (2 × 0.02240 + 0.005 + 35 × 0.10 / 720) + 4 + extras). Owner Linux quote, estimated Mumbai gp3 baseline, one charged public IPv4, no extra IOPS or throughput. At 1,536 common hours compute $68.81, address $7.68, disk $7.47, encrypted off-host backup allowance $1, transfer $2 and monitoring $1 give $98.51 including 12% contingency. That leaves $101.49 from $200 before unrelated use and $1.49 under the hosting ceiling. At 1,488 hours use $95.87. One justified 5 GiB expansion for the full 1,536 hours would raise the total to $99.71. Four private recovery hours on a separate 20 GiB host add about $0.11. Requote with actual month proration, residual storage and address hours, proxy, off-host storage and transfer, recovery, snapshot retention and uncovered taxes before spending. No paid log subscription. If gross forecast exceeds $100 or reserve falls below $100, stop and shorten hosting subject to owner review. Check [gp3](https://aws.amazon.com/ebs/pricing/) and [IPv4](https://aws.amazon.com/vpc/pricing/).
3. Preserve $90 monthly gross account budget. In Billing → Budgets check actual and forecast excluding credits and refunds, hosting tag including IP and disks, alerts $30/40/45 per month and total account $60/75/90. Check notification delivery. Daily manually reconcile gross spend and credits, watch $75/85/95 hosting and $125/115/105 remaining. [Budgets lag](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-managing-costs.html). At $95 projection review before continuing, stop early if ceiling or learning reserve threatened. Remove billable resources by March 1 00:00 IST (Feb 28 18:30 UTC).
4. **Unsigned private request.** Owner records checked balance ___, applicable rates and taxes ___, start/stop ___, gross worst case ___, remaining ___, recovery host hours ___, AZ ___, approved operator revision ___, security review ___, owner and UTC signature ___. Consent limited to synthetic SSH-only rehearsal with both caps. No public 80/443. No action until signed separately and technical gates cleared.

## 1 · Owner console after private authorization only

Sign in with MFA and limited temporary operator privileges. Mumbai VPC console → Create VPC only, 10.54.0.0/16, DNS resolution and hostnames enabled, no IPv6. Create subnets web 10.54.1.0/24 and db 10.54.2.0/24 in the same selected AZ. Disable automatic public assignment. Attach IGW. Explicitly associate web route table with local route and 0.0.0.0/0 to IGW. DB table has only local route. Inspect [effective associations](https://docs.aws.amazon.com/vpc/latest/userguide/subnet-route-tables.html). Default stateful SG return traffic, no default SG attached.

- Create web SG allowing TCP 22 from owner current fixed /32 only. DB SG TCP 22 and 3306 from dedicated web SG only. Neither allows 80, 443 or 8080, including owner. Web outbound TCP 22,3306 to DB SG, 443 for signed updates, 80 only if required for signed archives. DB needs no internet rule with offline packages below. Keep Amazon DNS and time synchronization. No broad inbound or SSH agent forwarding.
- EC2 launch wizard twice. Ubuntu Server 24.04 LTS official Canonical owner 099720109477 AMD64, t3.small, matching subnet and SG, fixed primary private addresses 10.54.1.10 and 10.54.2.10. No public auto assignment, no instance credentials. Encrypted gp3 root volumes, 15 GiB on web and 20 GiB on DB. Disable detailed monitoring, require IMDSv2, hop 1. Explicit Standard credits on each, verify after creation. Allocate and tag one EIP, associate web ENI only. Verify no DB public address, private-only route, and no open 80/443. Set billing and termination reminders. Stop on quota failures, forced Unlimited or upgrade prompt.
- Owner workstation retains private key. Verify host fingerprints against independently authenticated EC2 system output before accepting. Create aliases in protected SSH config, using owner-selected key paths and actual assigned EIP. Restrict forwarding on bastion to DB SSH and the local HTTPS listener using PermitOpen. Keep key recovery access. Never copy the DB administration key onto web.

```sshconfig
Host qn-web
    HostName REPLACE_WITH_EIP
    IdentityFile ~/.ssh/qn-web
Host qn-db
    HostName 10.54.2.10
    IdentityFile ~/.ssh/qn-db
    ProxyJump qn-web
Host qn-web qn-db
    User ubuntu
    IdentitiesOnly yes
    ForwardAgent no
    StrictHostKeyChecking yes
```

## 2 · Both EC2 consoles via SSH

Check before patching and again after reboot. If clock not synced, identity differs or Ubuntu signature checks fail, stop. Never add Docker group access or use unauthenticated packages.

```bash
set -euo pipefail
umask 077
. /etc/os-release
test "$ID:$VERSION_ID:$(dpkg --print-architecture):$(uname -m)" = ubuntu:24.04:amd64:x86_64
uname -r
nproc
free -m
df -h / /var
timedatectl status
test "$(timedatectl show -p NTPSynchronized --value)" = yes
sudo sshd -T | grep -E 'passwordauthentication|permitrootlogin|pubkeyauthentication'
sudo install -m 600 /dev/null /etc/ssh/sshd_config.d/00-qn.conf
printf '%s\n' 'PasswordAuthentication no' 'PermitRootLogin no' 'KbdInteractiveAuthentication no' 'AllowAgentForwarding no' | sudo tee /etc/ssh/sshd_config.d/00-qn.conf >/dev/null
sudo sshd -t && sudo systemctl reload ssh
sudo aa-status --enabled
```

Verify second SSH logins. Use signed Noble repositories through a temporary loopback-only Squid proxy on web, transported over two owner SSH tunnels. Keep Signed-By, time checks and TLS validation enabled. No NAT or inbound proxy rule. Use the same route for security maintenance. Never disable signature checks. If masking prevents package configuration or Squid refuses to run, stop for signed offline package review.DB uses signed updates over an ephemeral loopback relay through web. Use only these signed Ubuntu packages, not a second engine provider. Check Ubuntu security support first. Stop if the Free plan or network cannot support this arrangement.

```bash
# Web only
sudo apt-get update --error-on=any
sudo systemctl mask squid.service
sudo apt-get install -y squid
sudo systemctl is-active --quiet squid && exit 1
sudo tee /etc/squid/qn.conf >/dev/null <<'SQ'
http_port 127.0.0.1:3129
acl repo dstdomain archive.ubuntu.com security.ubuntu.com .ec2.archive.ubuntu.com
acl pkg port 80 443
http_access allow localhost repo pkg
http_access deny all
access_log none
SQ
if sudo ss -lntp | grep -Eq '(:3128|:3129) '; then exit 1; fi
sudo squid -k parse -f /etc/squid/qn.conf
sudo squid -N -f /etc/squid/qn.conf
```

Run foreground in separate session. Keep the service masked. No incoming 3128/3129 rule. Workstation in second terminal:

```bash
ssh -N -L 127.0.0.1:13129:127.0.0.1:3129 qn-web
# Another terminal
ssh -N -o ExitOnForwardFailure=yes -R 127.0.0.1:13129:127.0.0.1:13129 qn-db
```

On DB inspect /etc/apt/sources.list.d/ubuntu.sources and require official Ubuntu hostnames with Ubuntu archive keyring. Replace unavailable private regional mirrors with archive.ubuntu.com for Noble and security.ubuntu.com for security, preserving suites, components and Signed-By. Never forward a public proxy. On DB only:

```bash
printf '%s\n' 'Acquire::http::Proxy "http://127.0.0.1:13129/";' 'Acquire::https::Proxy "http://127.0.0.1:13129/";' | sudo tee /etc/apt/apt.conf.d/81qnproxy >/dev/null
```

Both hosts:

```bash
sudo apt-get update --error-on=any
sudo apt-get -s dist-upgrade
# Inspect removals and security notices first
sudo apt-get dist-upgrade -y
apt-cache policy docker.io docker-compose-v2
sudo apt-get install -y docker.io docker-compose-v2 ca-certificates curl openssl python3 gzip age
sudo systemctl is-enabled ssh.socket || sudo systemctl is-enabled ssh.service
sudo install -d -m 755 /etc/docker
sudo test ! -e /etc/docker/daemon.json
echo '{"log-driver":"json-file","log-opts":{"max-size":"10m","max-file":"3"},"live-restore":true}' | sudo tee /etc/docker/daemon.json >/dev/null
sudo dockerd --validate --config-file=/etc/docker/daemon.json
sudo systemctl enable docker
sudo systemctl restart docker
sudo docker compose version
sudo docker info --format '{{.Architecture}} {{.LoggingDriver}} {{.CgroupVersion}} {{.SecurityOptions}}'
sudo apt-get check
uname -r
test ! -f /run/reboot-required || echo 'Reboot required before deployment'
```

Close tunnels after removing only the new DB proxy setting with sudo unlink /etc/apt/apt.conf.d/81qnproxy. Stop foreground squid with Ctrl-C and verify with sudo ss -lntp. Repeat temporary route weekly and on advisory. If reboot needed run sudo systemctl reboot, reconnect web first, repeat kernel, NTP, SSH, disk and apt checks. Verify /run/reboot-required absent, applied kernel matches intended signed kernel and security updates are clear. Do not remove AppArmor or bypass Docker firewall handling. Use SG plus [Docker forwarding controls](https://docs.docker.com/engine/network/packet-filtering-firewalls/), inspect sudo iptables -S DOCKER-USER and sudo nft list ruleset. Verify actually denied access before any SG expansion. Abort if package origin, Compose features, no-remap rootful mounts, firewall backend or disk space differ from rehearsal assumptions.

## 3 · Owner workstation → private role packages

Use trusted clean checkout. Validate RC outer against trusted sidecar plus independent [RC record](../../evidence/07-ship/PROMPT52_8_EXECUTION.md), inner file list and hashes. No automatic pull. The [manifest](../../evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json) pins the three load archives. Java runtime tar is scan-only. Scope each private transfer. Confirm redistribution terms before even a third-party handover. No AWS keys, old fixtures, env, scan results or whole RC on hosts.

```bash
set -euo pipefail
umask 077
rev=cdcc25a5b86bb2ae71d25386850487a0e48b5c16
test "$(git rev-parse HEAD)" = "$rev"
manifest=evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json
rc=.local-secrets/qn528ci32/rc
zip=queuenexus-0.1.0-rc.1-linux-amd64.zip
(cd "$rc" && sha256sum -c "$zip.sha256")
stage=$(realpath "$(mktemp -d .local-secrets/private54.XXXXXXXX)")
unzip -q "$rc/$zip" -d "$stage/rc"
(cd "$stage/rc" && sha256sum -c SHA256SUMS)
cmp "$manifest" "$stage/rc/operator/$manifest"
unzip -q "$stage/rc/security-cleared-release-images.zip" -d "$stage/images"
python3 -S - "$manifest" "$stage/images" <<'PY'
import hashlib,json,pathlib,sys
m=json.load(open(sys.argv[1]))
for n in ['app','mysql','nginx']:
    p=pathlib.Path(sys.argv[2])/(n+'.tar')
    assert hashlib.sha256(p.read_bytes()).hexdigest() == m["downloads"]["security_cleared_release_images"]["archive_sha256"][p.name]
PY
for role in db web; do
  dst=$stage/$role
  mkdir -m700 "$dst"
  files=(deploy/ops.py deploy/split/split.py "$manifest")
  if [ "$role" = db ]; then
    files+=(deploy/split/db.yaml deploy/mysql/oracle-app-user.sh deploy/split/secure.sh)
    images=(mysql)
  else
    files+=(deploy/split/web.yaml compose.production-keys.yaml compose.bootstrap.yaml deploy/nginx)
    images=(app nginx)
  fi
  git archive "$rev" "${files[@]}" | tar -x -C "$dst"
  mkdir "$dst/images"
  for name in "${images[@]}"; do cp "$stage/images/$name.tar" "$dst/images/"; done
  (cd "$dst" && find deploy evidence images -type f -print0 > files0
   find . -maxdepth 1 -name 'compose.*yaml' -print0 >> files0
   sort -z files0 | xargs -0 sha256sum > SHA256SUMS)
  sha256sum "$dst/SHA256SUMS"
  ssh "qn-$role" 'umask 077; mkdir -m700 ~/qn-in'
  scp -pr "$dst/." "qn-$role:qn-in/"
done
```

Record each printed index digest out of band. On each EC2 host compare that digest before moving anything, require all OK. Verify sufficient disk first.

```bash
cd ~/qn-in
sha256sum SHA256SUMS
# Stop until digest matches owner copy
sha256sum -c SHA256SUMS
sudo install -d -m700 /opt/qn
sudo test ! -e /opt/qn/deploy
sudo cp -a deploy evidence images /opt/qn/
sudo chown -R root:root /opt/qn/{deploy,evidence,images}
sudo find . -maxdepth 1 -name 'compose.*yaml' -exec cp -a {} /opt/qn/ \;
sudo find /opt/qn -maxdepth 1 -name 'compose.*yaml' -exec chown root:root {} +
sudo chmod 700 /opt/qn
sudo -i
cd /opt/qn
set -euo pipefail
umask 077
chmod 755 deploy deploy/nginx deploy/nginx/snippets 2>/dev/null || test ! -d deploy/nginx
if test -d deploy/nginx; then find deploy/nginx -type f -exec chmod 644 {} +; fi
for image in images/*.tar; do df -BM /; docker load -i "$image"; df -BM /; done
python3 -S - <<'PY'
import json,subprocess,pathlib
m=json.load(open('evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json'))
for p in pathlib.Path('images').glob('*.tar'):
    r=m['images'][p.stem]
    ident=subprocess.check_output(['docker','image','inspect',r['tag'],'--format','{{.Id}} {{.Os}} {{.Architecture}}'],text=True).split()
    assert ident[0] in [r['config_digest'],r['docker_image_id']] and ident[1:]==['linux','amd64']
    print(p.stem,'identity OK')
PY
```

If any failure, quarantine new directory. Do not replace a verified release. Transfer DB images to recovery only during a separately authorized drill. Remove redundant private staging copies only under owner-controlled retention.

Before loading, confirm the protected archive checksum against the retained Prompt 52.8 record independently of the sidecar. In staging validate host-specific composition without secrets printed, after installing role inputs. The operator does not build or fetch. Never send the scanner runtime to EC2. If local Docker inspection before data transfer differs from the manifest, stop. For [official engine controls](https://docs.docker.com/engine/install/ubuntu/) use a single reviewed package origin. The signed Ubuntu archive path above is distinct from the Docker CE repository.

## 4 · Linux bind permissions and private PKI

Run as root with normal rootful Docker without user remapping. [Compose file secrets](https://docs.docker.com/reference/compose-file/services/#secrets) bind host files. Preserve non-symlink 0600, owner-only 0700 parent. Owner UID assignments below apply to source files, not just Compose metadata. Verify no corresponding interactive accounts on the hosts. No chmod 644 on credentials. CI32 config and layer checks give:

|Files|Owner UID:GID|Consumer|
|---|---|---|
|settings, mysql_root_password|0:0|root operator or Oracle root entrypoint|
|DB mysql_db_password, db_key, db_ca, db_cert|27:27|mysql daemon. Root entrypoint, health and sourced scripts can read these with normal root capabilities|
|Web mysql_db_password, db_trust, delivery and platform files including bootstrap|10001:10001|Java USER, no root secret|
|https_certificate and https_private_key|101:101|Compose ingress overrides image root|

Oracle image starts as root then mysqld changes identity. Shell fragments under deploy/mysql and deploy/split must be non-executable, root-owned 0644, readable to entrypoint and sourced rather than executed. Preserve their arrays. Require on-target readability of secrets and existing operator checks. Do not chown project directory to application. If Linux Compose, daemon or UID mapping prevents reading, stop and request a bounded role-specific mount/ownership correction. No relaxed validation.

Owner generates new private offline DB and HTTPS CAs. Do not send CA keys to EC2. For both request files below use authenticated workstation channels. In each SSH root shell define:

```bash
cd /opt/qn
set -euo pipefail
umask 077
op(){ python3 -BS deploy/split/split.py "$role" "$project" "$@"; }
# On DB
read -rp 'Role (db or web): ' role
case $role in db|web) project=qn54demo$role ;; *) exit 1 ;; esac
# Verify role and project on this host before continuing.
d=$PWD/.local-secrets/$project
mkdir -p -m700 .local-secrets
mkdir -m700 "$d"
cd "$d"
if [ "$role" = db ]; then
  printf 'DB_BIND=10.54.2.10\n' >settings
  openssl rand -hex 32 | tr -d '\n' >mysql_root_password
  openssl rand -hex 32 | tr -d '\n' >mysql_db_password
  openssl req -new -newkey rsa:3072 -nodes -subj /CN=db.internal -keyout db_key -out host.csr
  chmod 644 /opt/qn/deploy/mysql/oracle-app-user.sh /opt/qn/deploy/split/secure.sh
else
  printf '%s\n' DB_NAME=db.internal DB_IP=10.54.2.10 HTTPS_BIND=10.54.1.10 HTTPS_NAME=demo.example.org HTTPS_PORT=443 >settings
  openssl req -new -newkey rsa:3072 -nodes -subj /CN=demo.example.org -keyout https_private_key -out host.csr
fi
install -o ubuntu -g ubuntu -m600 host.csr /home/ubuntu/host.csr
cd /opt/qn
```

Owner offline workstation with openssl, keytool and fresh directory. Use the following rehearsal names only. Verify CSRs match host fingerprints and expected public keys independently.

```bash
mkdir -m700 "$stage/pki"
cd "$stage/pki"
for role in db web; do
  scp "qn-$role:host.csr" "$role.csr"
  openssl req -verify -noout -in "$role.csr"
  dns=db.internal
  if [ "$role" = web ]; then dns=demo.example.org; fi
  openssl req -x509 -newkey rsa:3072 -sha256 -days 90 -subj "/CN=QN-$role-local" -addext basicConstraints=critical,CA:TRUE -addext keyUsage=critical,keyCertSign,cRLSign -keyout "$role.key" -out "$role.ca"
  printf 'subjectAltName=DNS:%s\nextendedKeyUsage=serverAuth\nbasicConstraints=critical,CA:FALSE\n' "$dns" > "$role.ext"
  openssl x509 -req -in "$role.csr" -CA "$role.ca" -CAkey "$role.key" -CAcreateserial -days 30 -sha256 -extfile "$role.ext" -out "$role.crt"
  openssl verify -CAfile "$role.ca" -verify_hostname "$dns" -purpose sslserver "$role.crt"
  scp "$role.ca" "$role.crt" "qn-$role:"
done
keytool -importcert -alias db -file db.ca -keystore db_trust -storetype JKS -storepass changeit
scp db_trust qn-web:
```

Confirm CA fingerprint before import. Public trust store contains CA only. Calendar renewal on day 14, issue new CSRs and certificates, stop web, replace keys and certificates, recreate containers and verify chain and smoke before expiry. No DNS provider or publicly trusted certificate needed in private rehearsal.

Before crossing hosts compare operator SSH aliases, instance IDs, SGs and role. Never create secrets on the wrong host. The public IPv4 is for SSH and egress only. Check service logs without secrets. Use [Standard mode](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/burstable-performance-instances-standard-mode.html), [SG rules](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-security-groups.html) and [Ubuntu package verification](https://ubuntu.com/server/docs/how-to/software/package-management/). The underlying Free account restrictions and owner credit balance override the deployment worksheet.

## 5 · Private activation only after all preceding checks

In both role shells from step 4 run the corresponding block. Validate that DB CA on web matches independently verified signing fingerprint. For the one fresh application password use a one-time private binary pipe initiated by the owner. It contains only the new demo service token, never a historical owner password. Use a bastion account with verified endpoints and authorized passwordless restricted provisioning helper or use authenticated encrypted offline transfer if sudo requires a TTY. No password prompts on stdin.

```bash
# Owner workstation, only with dedicated, freshly initialized DB and SSH host verification
set -o pipefail
ssh -T qn-db 'sudo -n cat /opt/qn/.local-secrets/qn54demodb/mysql_db_password' |
ssh -T qn-web 'sudo -n sh -ec "umask 077; set -C; cat > /opt/qn/.local-secrets/qn54demoweb/mysql_db_password"'
```

DB root shell:

```bash
cd /opt/qn
install -m600 -o27 -g27 /home/ubuntu/db.ca "$d/db_ca"
install -m600 -o27 -g27 /home/ubuntu/db.crt "$d/db_cert"
chown 27:27 "$d"/{db_key,mysql_db_password}
chmod 600 "$d"/{db_*,mysql_*}
openssl verify -CAfile "$d/db_ca" -verify_hostname db.internal "$d/db_cert"
for f in db_ca db_key db_cert mysql_db_password; do
  test "$(stat -c %u:%g:%a "$d/$f")" = 27:27:600
done
op validate
op start
docker exec -u 27:27 "$project-mysql-1" sh -ec 'for f in db_ca db_key db_cert mysql_db_password; do test -r "/run/secrets/$f"; done; test ! -r /run/secrets/mysql_root_password'
dbexec(){ docker exec -i "$project-mysql-1" sh -ec 'export MYSQL_PWD=$(cat /run/secrets/mysql_db_password); exec mysql --ssl-mode=REQUIRED -h127.0.0.1 -u "$MYSQL_USER" -N queuenexus' ; }
dbexec <<'SQL'
SELECT VERSION(),CURRENT_USER(),@@require_secure_transport;
SHOW GRANTS;
SHOW SESSION STATUS LIKE 'Ssl_cipher';
SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE();
SQL
docker exec "$project-mysql-1" sh -ec 'export MYSQL_PWD=$(cat /run/secrets/mysql_root_password); exec mysql --protocol=socket -uroot -Nse "SELECT user,host,ssl_type FROM mysql.user WHERE user=0x716e5f617070"'
docker inspect -f '{{.State.Health.Status}}' "$project-mysql-1"
```

Require fresh zero tables, 8.4.13, qn_app at %, transport enabled, nonempty cipher, schema-only grants and ANY for the SSL requirement. Require healthy. Verify volume initialized once and no remote root. If partial, isolate and preserve, never automatically reinitialize. TLS bootstrap may require separately approved adjustment on real Oracle Linux hosts. Do not enable plaintext fallback.

Web root shell:

```bash
cd /opt/qn
install -m600 -o101 -g101 /home/ubuntu/web.crt "$d/https_certificate"
install -m600 -o10001 -g10001 /home/ubuntu/db_trust "$d/db_trust"
chown 101:101 "$d/https_private_key"
python3 -BS - "$d" <<'PY'
import sys,pathlib,secrets,base64,os
p=pathlib.Path(sys.argv[1])
for name,tag in [('delivery','d1'),('platform_fingerprint','p1')]:
    (p/(name+'_active_key')).open('x').write(tag)
    (p/(name+'_keys')).open('x').write(tag+':'+base64.b64encode(secrets.token_bytes(32)).decode())
for suffix,value in [('username','qn_admin'),('password',secrets.token_urlsafe(32)),('enabled','true')]:
    (p/('platform_bootstrap_'+suffix)).open('x').write(value)
PY
chown 10001:10001 "$d"/{mysql_db_password,delivery_*,platform_*}
chmod 600 "$d"/*
for f in "$d"/*; do stat -c '%n %u:%g %a' "$f"; done
timeout 5 bash -c 'exec 3<>/dev/tcp/10.54.2.10/3306'
op validate --bootstrap
op start --bootstrap
op smoke
docker exec "$project-app-1" id
docker exec "$project-app-1" sh -ec 'test "$(id -u)" = 10001; for f in /run/secrets/*; do test -r "$f"; done; test ! -e /run/secrets/mysql_root_password'
docker exec "$project-ingress-1" nginx -t
```

Using a separate trusted browser profile on workstation trust web.ca only there. Open ssh -N -L 127.0.0.1:18443:10.54.1.10:443 qn-web. For a browser use an isolated resolver mapping demo.example.org to 127.0.0.1, check forwarded port policy, prefer port 443 on dedicated workstation loopback if necessary. In another terminal in pki directory:

```bash
curl --fail --silent --show-error --cacert web.ca --connect-to demo.example.org:443:127.0.0.1:18443 https://demo.example.org/actuator/health/readiness
```

Require UP, valid certificate and working private administrative login. Owner retrieves first login privately via secure password manager without transcript. Create one synthetic booking and record opaque ID privately. Disable bootstrap immediately, quarantine one-time files outside role directory. No real enquiry. Web: op start then op smoke. DB:

```bash
dbexec <<'SQL'
SELECT version,success FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1;
SELECT COUNT(*) FROM flyway_schema_history WHERE success=0;
SELECT COUNT(*),COUNT(DISTINCT est_id) FROM reservation;
SQL
```

Require V20 successful, zero failed, expected synthetic count. On both machines in separate terminal during startup, restart and restore:

```bash
free -m
df -h /
sudo docker stats --no-stream --format '{{.Name}} {{.CPUPerc}} {{.MemUsage}} {{.PIDs}}'
sudo docker ps -q | xargs -r sudo docker inspect -f '{{.Name}} {{.RestartCount}} {{.State.OOMKilled}} {{.State.Status}}'
sudo journalctl -k --since today | grep -iE 'oom|killed process' || true
vmstat 2 5
```

On dedicated hosts require no OOMs, healthy containers, no persistent swap or repeated restarts, available memory at least 256 MiB, free disk above the stricter storage threshold in this checklist, and credit trend consistent with Standard baseline. Verify EC2 status, CPUCreditBalance and Standard mode independently. Cold boot success is not ten-user acceptance. Stop web via op stop, DB op restart then SQL above, web op start and op smoke. Require same reservation accessible to correct synthetic user and denied to foreign context. No performance rerun.

## 6 · Owner recovery and teardown

Before bootstrap preserve a private encrypted owner recovery copy of both role inputs, excluding one-time bootstrap, and all key versions needed for encrypted fields. Use offline recovery identity. Owner creates age-keygen -o recovery.key in offline vault and exports age-keygen -y recovery.key > recipient.txt. Copy only the public recipient to each host as /home/ubuntu/recipient.txt and authenticate its fingerprint. Maintain daily and before-change backup checkpoints. Pause writes, then DB root:

```bash
set -euo pipefail
cd /opt/qn
umask 077
b=$(mktemp -d /var/backups/qn.XXXXXXXX)
op backup --archive "$b/demo.gz"
gzip -t "$b/demo.gz"
tar -C "$b" -cf - demo.gz demo.gz.json | age -R /home/ubuntu/recipient.txt -o "$b/demo.age"
install -o ubuntu -g ubuntu -m600 "$b/demo.age" /home/ubuntu/demo.age
sha256sum "$b/demo.age"
```

Web and DB separately, after bootstrap files removed, encrypt project keys to that same recipient with tar -C "$d" -cf - . | age -R /home/ubuntu/recipient.txt -o /home/ubuntu/role.age then chown ubuntu:ubuntu /home/ubuntu/role.age and chmod 600. Verify recipient before every export. Owner:

```bash
out=$(mktemp -d)
scp qn-db:demo.age "$out/"
for host in db web; do scp "qn-$host:role.age" "$out/$host.age"; done
sha256sum "$out"/*.age
age -d -i recovery.key "$out/demo.age" | tar -C "$out" -xf - demo.gz demo.gz.json
gzip -t "$out/demo.gz"
```

Use only encrypted workstation storage and authenticated side hashes. Seven rolling daily backups, check newest within 24 hours. After verifying off-host ciphertext, remove only temporary plaintext pairs and transfer copies per retention. Restore on separately authorized clean private ENI in same AZ, same bootstrap and image checks as DB. Temporarily add TCP 3306 from web SG only after stopping original web. New role=restore, project=qn54drrestore, DB_BIND equals new ENI. Use new root password, new signed key/cert for db.internal and matching qn_app password as restored web, retain CA and matching delivery and fingerprint keyrings. Transfer only decrypted pair through authenticated SSH to recovery host, verify hash against offline copy, install root-only under /secure. No key sent to recovery machine for age. In its root shell from /opt/qn:

```bash
role=restore; project=qn54drrestore
op validate
op start
op restore --archive /secure/demo.gz --confirm qn54drrestore
# Run dbexec schema and reservation checks above against this project
```

Keep original web stopped and DB isolated from recovery traffic. Web root, only with verified matching key backup, set RECOVERY_IP to dedicated recovery private IP, verify it differs from primary. Recreate web without bootstrap using a separate project, same HTTPS ENI. Do not run two listeners together.

```bash
test "$role" = web
test "${RECOVERY_IP:?}" != 10.54.2.10
[[ $RECOVERY_IP =~ ^10\.54\.2\.[0-9]{1,3}$ ]]
op stop
orig=$project
project=qn54drweb
mkdir -m700 ".local-secrets/$project"
cp -a "$d/." ".local-secrets/$project/"
sed -i "s/^DB_IP=.*/DB_IP=${RECOVERY_IP:?}/" ".local-secrets/$project/settings"
op validate
op start
op smoke
# Verify booking in browser and restored DB sessions before proceeding
op stop
project=$orig
op start
op smoke
```

Verify exact recovery backend with SELECT COUNT(*) FROM information_schema.processlist WHERE USER='qn_app' on restore while web is up, original has no app pool. Confirm foreign booking denial, TLS and login. Record elapsed restore time versus four hours. Stop recovery via op stop on recovery DB, remove temporary SG rules and terminate only recovery resources in console. On failure isolate restore, preserve encrypted evidence, keep public SG closed and revert web to original project only after confirming correct data. If ceiling prohibits an extra host use a separately approved isolated local recovery machine or hold recovery. Never restore live in place.

Daily owner checklist: verify budget, credit balance, service health, disk, patch status, CA expiry and backup age. Stop immediately on gate failure, untrusted hash, widening SG, capacity failure or reserve risk. Keep SSH recovery, revoke affected keys, capture only sanitized diagnostics, stop web then DB. At sunset take final encrypted copy, terminate both instances, verify all tagged volumes, snapshots, addresses, routes and monitoring costs including retained IP. Check bills after lag. Public go still needs separate approval, domain and trusted renewal, management restriction, full unresolved risk signatures, fresh SD-04 and host review, private recovery proof, manual synthetic checks and ten-user fit.

## Storage checks

Use the approved 15 GiB web and 20 GiB DB roots. Preserve AMD64 CI32, both t3.small hosts and DB isolation. Validate recovery on a separate target. No in-place shrinking or spending authority.

### Baseline and peak space

Measured offline from the SHA-verified CI32 Docker save files in protected storage. Archive bytes count tar headers and compressed layers. The second number sums logical regular-file bytes after decompressing every layer, including superseded paths. Neither measures allocated EC2 blocks, filesystem metadata, writable layers or containerd retention.

|Role|Archive bytes|Layer file bytes|Archive / layer payload MiB|
|---|---:|---:|---:|
|App|164437504|359717533|156.82 / 343.05|
|Nginx|29168640|69427129|27.82 / 66.21|
|MySQL|322262528|789240579|307.33 / 752.68|

Web receives about 185 MiB and DB about 307 MiB. No Java runtime tar, scan cache, entire RC or full extraction tree on hosts. The private transfer worksheet can temporarily duplicate role tars between home and /opt. Keep scratch to one image at a time. Do not stage releases on live hosts alongside another unbudgeted copy.

|Planning allocation in GiB, estimates|Web|DB|
|---|---:|---:|
|Ubuntu, kernel, Docker, Compose, signed packages and temporary proxy where needed|5.50|5.50|
|One retained role archive set rounded up|0.20|0.31|
|Engine layers, compressed content, metadata, writable layers|1.00|1.75|
|Temporary transfer copy plus load scratch|0.75|1.25|
|Update downloads and second kernel|1.50|1.50|
|Operational logs and transient rotation margin|0.50|0.50|
|MySQL data including system schema, redo, undo, temp and indexes|0|1.50|
|48-hour binary log allowance, not a hard limit|0|0.75|
|Encrypted key export or dump, encrypted copies, restore work|0.25|1.50|
|Total overlapping peak before filesystem overhead|9.70|14.56|

No swap assumed. Additional swap costs its full size, may hold sensitive memory and can hide RAM failure. Require separate approval and re-budget if needed. The encrypted root also carries EFI, reserved blocks and ext4 overhead. At 15 GiB even an ideal 25% free floor allows only 11.25 GiB used. Web appears plausible. The DB peak exceeds that allowance by 3.31 GiB. At 20 GiB the DB still needs measurement. A short synthetic dataset cannot bound 48 hours of writes. Do not assume that clean startup proves recoverability.

At 20 GiB nominal, the estimated DB peak of 14.56 GiB leaves only 0.44 GiB above a 25% reserve before filesystem overhead. Measure actual headroom before every overlapping phase. Sequence transfer, loading, updates and restore to avoid overlap. Never assume the DB can shrink. Stream restoration into an independent target and include resulting data, temporary tables and binlogs.

### Read-only sampling procedure

Run these in the dedicated host root shell. Use service-specific projects from the worksheet. Treat output as private. For unstarted services omit their commands. Inspect Docker's actual storage and filesystem, including containerd when enabled.

```bash
space(){
  date -u
  lsblk -o NAME,SIZE,FSTYPE,MOUNTPOINTS
  df -BM / /var /opt
  df -i /
  findmnt -no SOURCE,FSTYPE,OPTIONS /
  docker info --format '{{.DockerRootDir}} {{.Driver}} {{.LoggingDriver}}'
  docker system df
  journalctl --disk-usage
  swapon --show
  for path in /var/lib/docker /var/lib/containerd /var/log /opt/qn/images /var/backups /home/ubuntu/qn-in; do
    if test -d "$path"; then du -xsm "$path"; fi
  done
}
space
```

Use a second terminal during each transient phase, with the same function defined. Run while true; do date -u; df -BM /; df -i /; sleep 5; done and end with Ctrl-C. Do not add nested du and Docker totals to df usage. Record before, lowest available and after. For DB use the authenticated dbexec function from section 5:

```bash
dbexec <<'SQL'
SELECT @@binlog_expire_logs_seconds,@@log_error,@@general_log,@@slow_query_log,@@log_output;
SELECT SUM(data_length+index_length) FROM information_schema.tables WHERE table_schema=DATABASE();
SQL
# Local database administrator only. Do not grant replication inspection to the application.
docker exec "$project-mysql-1" sh -ec 'export MYSQL_PWD=$(cat /run/secrets/mysql_root_password); exec mysql --protocol=socket -uroot -Nse "SHOW BINARY LOGS"'
docker exec "$project-mysql-1" du -sm /var/lib/mysql
```

|Mandatory stop point|Required observations|
|---|---|
|Immediately after OS and Docker installation|Effective root size and baseline, free inodes, patch high water and daemon store.|
|After transfer and extraction|Local protected workspace, both EC2 staging directories and projected Docker import scratch. ZIP extraction is workstation-only.|
|After each image load|Engine data, temporary peak and ID validation. Count retained tars.|
|After initialization and Flyway|MySQL physical volume, SQL data and binlog aggregate, then V20 growth. Require 172800 seconds.|
|After web startup and restart|Both hosts, including journal, writable layers and temporary space. Check again after first normal patch cycle.|
|Before, during and after backup and recovery|Measure simultaneous plaintext gzip, encrypted staging and transfer copies, isolated restore volume, binlog growth, key bundle and restored-app smoke. Retain seven verified daily encrypted off-host sets.|
|Every day and before maintenance|Use measured high-water deltas, 48-hour writes and next scheduled peak. No new traffic generator.|

Require available bytes **above both 25% of actual filesystem size and 3 GiB** through the projected worst phase, including growth to next inspection. Keep more than 20% inodes free. Warn at 65% used or insufficient projected margin. Stop new writes and nonessential transfers before 75% usage, unknown peak or inode failure. Protect backups and encryption keys, retain evidence and request expansion. No recovery by deleting database files, pruning Docker or reducing backup retention.

### EBS growth after separate approval

Owner verifies current [Elastic Volumes requirements](https://docs.aws.amazon.com/ebs/latest/userguide/modify-volume-requirements.html), account access, actual balance and incremental GiB-hours. Make a verified encrypted off-host backup first and quote any protective snapshot separately. EC2 → Volumes → match instance, ENI, volume ID, encryption and AZ → Modify volume → increase only the affected gp3 size to 20 GiB, keep baseline throughput and IOPS. Confirm price and wait for optimizing or completed with larger device visible. No reduction in place. Do not rely on instantaneous repeat modifications.

For a verified plain ext4 root on the first partition of an NVMe EBS disk only, after matching serial to that specific volume:

```bash
lsblk -o NAME,SERIAL,SIZE,TYPE,FSTYPE,MOUNTPOINTS
findmnt -no SOURCE,FSTYPE /
test "$(findmnt -no FSTYPE /)" = ext4
test "$(readlink -f "$(findmnt -no SOURCE /)")" = /dev/nvme0n1p1
sudo growpart -N /dev/nvme0n1 1
sudo growpart /dev/nvme0n1 1
sudo resize2fs /dev/nvme0n1p1
space
```

Skip completed partition or filesystem expansion after confirming actual sizes. Require cloud-guest-utils and e2fsprogs beforehand. For other layouts stop and review [AWS filesystem instructions](https://docs.aws.amazon.com/ebs/latest/userguide/recognize-expanded-volume-linux.html). Never format, shrink or guess device names. Verify health, persistence, capacity gates and forecast again. If blocked, keep ingress closed and recover on separately approved encrypted storage.

## Operational retention policy

**Three days of bounded operational history, rotated at 00:00 UTC daily.** Apply to app, ingress, MySQL operational output and disposable host logs. This policy is approved but not activated. Before relying on it, prove retention across rotations and a restart, verify byte limits and separate protected records. Premature loss or retention beyond policy is a failure. The illustrative shared journal below cannot enforce per-record expiry by itself. Hold activation if its measured behavior fails these checks. Do not silently substitute three files or a best-effort time window.

Approved under SA-D153. No deployment defaults changed. The exact archived app JAR maps QUEUENEXUS_LOG_RETENTION_DAYS to logging.logback.rollingpolicy.max-history with default 14. No packaged custom Logback config, logging.file.name or logging.file.path in that properties file. [Web](../../deploy/split/web.yaml) sets 14 explicitly, so changing only a host variable will not replace it. An approved deployment override setting the container environment to 3 works without rebuilding after recreation. [Spring Boot file history](https://docs.spring.io/spring-boot/reference/features/logging.html) counts rolling periods for file appenders. This console setup needs independent time controls. Keep no duplicate app file sink.

Nginx uses sanitized stdout access and stderr warnings. App and ingress have json-file 10m × 3 each, roughly 60 MiB combined. These are files, not days. [DB](../../deploy/split/db.yaml) inherits Docker daemon logging, with 10m × 3 only if installed as instructed. Verify Oracle error destination via SQL and compare stderr recovery diagnostics before switching. Do not enable SQL statement logging. Hold if an additional error file is active pending a supported rotation path.

**Candidate implementation for validation only.** Pass as final reviewed Compose file in the operator per role for start, restart and validation. Require effective config check and controlled recreation after backup. Replace each service logging block completely using Compose !override (v2.24.4 or newer), never merge json-file options into journald. Keep daemon size defaults for unrelated service starts. Verify actual service names and IDs before editing.

```yaml
# Web projection
services:
  app:
    environment:
      QUEUENEXUS_LOG_RETENTION_DAYS: "3"
    logging: !override
      driver: journald
      options: {tag: qn-app}
  ingress:
    logging: !override
      driver: journald
      options: {tag: qn-ingress}
---
# DB and isolated recovery projection in a separate file
services:
  mysql:
    logging: !override
      driver: journald
      options: {tag: qn-mysql}
```

Use [Docker journald](https://docs.docker.com/engine/logging/drivers/journald/) only after per-host verification that no duplicate cache or application files accumulate. Adopt the following [journal controls](https://www.freedesktop.org/software/systemd/man/latest/journald.conf.html) only on dedicated hosts after preserving required security evidence independently. The default journal is shared with OS logs. If evidence cannot be separated first, hold this change and request a dedicated sink. No retroactive host cleanup.

```ini
# /etc/systemd/journald.conf.d/60-qn.conf
[Journal]
Storage=persistent
SystemMaxUse=256M
SystemKeepFree=3G
SystemMaxFileSize=16M
RuntimeMaxUse=32M
MaxFileSec=1day
MaxRetentionSec=3day
```

At first install verify persistent storage and effective drop-ins. During an authorized rehearsal use systemctl restart systemd-journald and journalctl --flush. Schedule systemd service Type=oneshot with ExecStart=/usr/bin/journalctl --rotate and timer OnCalendar=*-*-* 00:00:00 UTC, Persistent=true, WantedBy=timers.target. To limit stale archived records run a separate hourly archive-only vacuum with journalctl --vacuum-time=72h --vacuum-size=256M only after evidence separation. Never target active files. Daily roll plus size rolls, expiry by whole archived journals and periodic cleanup **cannot guarantee exact per-message deletion at 72 hours**. An old entry may persist through part of another day; space pressure may evict earlier. Do not activate this approach if it fails the three-day retention requirement. Require an independently tested dedicated operational sink with timestamp filtering and explicit evidence exclusion before activation.

Before relying on the policy inspect systemd-analyze cat-config systemd/journald.conf, systemctl list-timers, journalctl --disk-usage, docker inspect --format '{{.HostConfig.LogConfig.Type}}' per service, and journalctl -t qn-mysql --since today --no-pager -n 1 in a private session. Check all three tags, UTC boundaries, old and new timestamps and loss counters across three daily rotations and a restart. Issue local warning at 200 MiB. Budget 512 MiB per host for journals, active files, apt, Docker and remaining host logs. Check du daily, retain bounded Ubuntu logrotate controls and exclude Docker data. Journal limits are soft; if an absolute total is required, approve an isolated quota with tested full-disk handling first. No CloudWatch log subscription or recurring monitor required.

Exclude all database contents, business audit, lifecycle history, repeat and idempotency records, delivery keys, security evidence, access investigations, legally required records and recovery material from this policy. Preserve access-controlled encrypted evidence before journal expiry or on incident hold. MySQL binary logs keep the independent 172800-second expiry with server-managed rotation. Never unlink binlogs, truncate Docker-managed files, purge volumes or reduce seven encrypted off-host daily backups. Revert via original role definitions and controlled recreation, retaining archived evidence. Fresh SD-04 and independent private and public approvals still apply.
