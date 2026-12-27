#!/bin/bash
set -eu
. performance/sample.sh
test -s "$w/follow.json"
out=$w/aware
mkdir "$out"
best=0
for stage in 25 50 100 200; do
  rate=$stage
  sec=30
  prefix="$out/$stage"
  db "SHOW GLOBAL STATUS WHERE Variable_name IN ('Threads_connected','Threads_running','Innodb_row_lock_waits','Innodb_row_lock_time','Max_used_connections')" > "$prefix.before"
  "$w/k6" run --quiet --address 127.0.0.1:16532 -e FILE="$w/follow.json" -e RATE="$rate" -e DURATION="$sec" --summary-export "$prefix.summary" performance/followup/mixed.js >"$prefix.log" 2>&1 &
  pid=$!
  while kill -0 "$pid" 2>/dev/null; do
    ps -p "$pid" -o %cpu=,rss= >> "$prefix.gen" || true
    docker stats --no-stream --format '{{.Name}} {{.CPUPerc}} {{.MemUsage}}' qn532-{app,mysql,ingress}-1 >> "$prefix.stats"
    db "SELECT COUNT(*) FROM information_schema.processlist" >> "$prefix.connections"
  done
  ret=0
  wait "$pid" || ret=$?
  db "SHOW GLOBAL STATUS WHERE Variable_name IN ('Threads_connected','Threads_running','Innodb_row_lock_waits','Innodb_row_lock_time','Max_used_connections')" > "$prefix.after"
  docker inspect --format '{{.State.Health.Status}} {{.RestartCount}} {{.State.OOMKilled}}' qn532-{app,mysql,ingress}-1 | grep -cx 'healthy 0 false' | grep -qx 3
  test "$ret" = 0 || break
  python3 -S performance/followup/gate.py "$prefix" "$rate" "$sec" || break
  best=$stage
done
if [ "$best" -gt 0 ]; then
  echo "Review samples and health before hold at $best/s"
fi
