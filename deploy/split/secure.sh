# Sourced after Oracle application provisioning, using the same socket array.
set -e
[[ "$MYSQL_USER" == qn_app ]] || exit 1
printf "ALTER USER 'qn_app'@'%%' REQUIRE SSL;\n" | "${mysql[@]}"
