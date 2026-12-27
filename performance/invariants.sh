set -eu
. performance/sample.sh
db "$(cat performance/invariants.sql)"
docker logs qn532-ingress-1 2>&1 | awk '/"GET"/ {print $5}' | sort | uniq -c
