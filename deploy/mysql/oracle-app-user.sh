#!/bin/bash
# Sourced by the official Oracle MySQL entrypoint once, on a fresh data volume.
# Its root-only socket client array `mysql` already selects the initialized DB.
set -e
[[ -r /run/secrets/mysql_db_password ]] || { echo >&2 'QueueNexus app password file missing'; exit 1; }
[[ "${MYSQL_USER:-}" =~ ^[A-Za-z][A-Za-z0-9_]{2,63}$ ]] || { echo >&2 'Invalid QueueNexus app user'; exit 1; }
[[ "$MYSQL_USER" != root && "$MYSQL_USER" != healthchecker ]] || { echo >&2 'Reserved QueueNexus app user'; exit 1; }
[[ "${MYSQL_DATABASE:-}" == queuenexus ]] || { echo >&2 'Unexpected QueueNexus database'; exit 1; }
qn_app_password="$(cat /run/secrets/mysql_db_password)"
[[ "$qn_app_password" =~ ^[A-Za-z0-9_-]{32,128}$ ]] || { echo >&2 'Invalid QueueNexus app password file'; exit 1; }
printf "CREATE USER '%s'@'%%' IDENTIFIED BY '%s';\nGRANT ALL ON \`queuenexus\`.* TO '%s'@'%%';\n" \
  "$MYSQL_USER" "$qn_app_password" "$MYSQL_USER" | "${mysql[@]}"
unset qn_app_password
