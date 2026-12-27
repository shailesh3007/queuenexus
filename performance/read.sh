set -eu
umask 077
. performance/sample.sh
for pair in warm:5:30 base:10:60 normal:25:60 moderate:50:60 heavy:100:60 stress:200:60; do
  IFS=: read -r name rate duration <<< "$pair"
  if ! stage "$name" "$rate" "$duration" read; then
    test -s "$w/$name.summary" || exit 1
    break
  fi
done
stage immediate 10 60 read || test -s "$w/immediate.summary"
# Give existing rate limits a full quiet window. No application resets.
sleep 60
stage recovery 10 60 read
