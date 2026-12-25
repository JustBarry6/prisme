#!/bin/sh
# Loads example claims for the demo users of the realm. Safe to run again: existing example claims are kept as they are.
# Usage: docker compose --profile demo run --rm demo-data
set -e

users=/tmp/demo-users.csv

# The claims refer to users by their Keycloak id, which differs in every installation
PGPASSWORD="$KEYCLOAK_DB_PASSWORD" psql -v ON_ERROR_STOP=1 -h postgres -U "$KEYCLOAK_DB_USER" -d "$KEYCLOAK_DB_NAME" --csv -t -c "
    SELECT u.username, u.id, u.first_name || ' ' || u.last_name
    FROM user_entity u JOIN realm r ON r.id = u.realm_id
    WHERE r.name = 'prisme' AND u.first_name IS NOT NULL AND u.last_name IS NOT NULL" > "$users"

PGPASSWORD="$POSTGRES_PASSWORD" psql -v ON_ERROR_STOP=1 -q -h postgres -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
    -v currency="$CURRENCY" -f /demo/demo-data.sql
