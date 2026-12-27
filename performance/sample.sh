set -eu
umask 077
export COMPOSE_DISABLE_ENV_FILE=1
w="$PWD/.local-secrets/qn532"
dc(){ docker compose --env-file .env.qn532 -p qn532 -f compose.production.yaml -f compose.production-keys.yaml -f compose.oracle-private.yaml -f "$w/net.yaml" "$@"; }
ops(){ python3 -S deploy/ops.py --project qn532 --env-file .env.qn532 --release-manifest evidence/07-ship/PROMPT52_7_CI32_RELEASE_MANIFEST.json "$@"; }
db(){ docker exec qn532-mysql-1 sh -ec 'MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql -N -u "$MYSQL_USER" queuenexus -e "$1"' sh "$1"; }
export SSL_CERT_FILE="$w/https_certificate" K6_NO_USAGE_REPORT=true
stage(){
 name=$1
 test ! -f "$w/$name.summary" || return 2
 rate=$2
 sec=$3
 db "SHOW GLOBAL STATUS WHERE Variable_name IN ('Threads_connected','Innodb_row_lock_waits','Innodb_row_lock_time','Threads_running')" > "$w/$name.before"
 case "$4" in read) users=sessions;; mutate) users=actors;; *) return 2;; esac
 "$w/k6" run --quiet -e FILE="$w/$users.json" -e MODE="$name" -e RATE="$rate" -e DURATION="$sec" --summary-export "$w/$name.summary" "performance/$4.js" > "$w/$name.log" 2>&1 &
 pid=$!
 while kill -0 "$pid" 2>/dev/null; do
   ps -p "$pid" -o %cpu=,rss= >> "$w/$name.generator" || true
   docker stats --no-stream --format '{{.Name}} {{.CPUPerc}} {{.MemUsage}}' qn532-{app,mysql,ingress}-1 >> "$w/$name.stats"
 done
 ret=0
 wait "$pid" || ret=$?
 db "SHOW GLOBAL STATUS WHERE Variable_name IN ('Threads_connected','Innodb_row_lock_waits','Innodb_row_lock_time','Threads_running')" > "$w/$name.after"
 echo "$name $ret"
 return "$ret"
}

