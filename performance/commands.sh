set -eu
. performance/sample.sh
for name in single multi; do
  q='select action,count(*) from business_audit group by action; select operation,count(*) from operation_outcome group by operation'
  db "$q" > "$w/$name.pre"
  stage "$name" 0 0 mutate
  db "$q" > "$w/$name.post"
  python3 -S - "$w/$name.summary" <<'PY'
import json,sys
m=json.load(open(sys.argv[1]))['metrics']
assert m['http_reqs']['count']==21 and m['effects']['count']==18 and m['replays']['count']==3
assert m['http_req_failed']['value']<.01 and m['http_req_duration']['p(95)']<=1000 and m['http_req_duration']['p(99)']<=2000
PY
done
