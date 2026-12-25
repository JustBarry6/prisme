#!/bin/sh
# Renders the runtime configuration of the Angular app from environment variables at container start.
# Only the listed variables are substituted, everything else in the template stays untouched.
set -eu

: "${OIDC_ISSUER_URI:?OIDC_ISSUER_URI is required}"
: "${OIDC_CLIENT_ID:?OIDC_CLIENT_ID is required}"
: "${CURRENCY:?CURRENCY is required}"

envsubst '${OIDC_ISSUER_URI} ${OIDC_CLIENT_ID} ${CURRENCY}' \
  < /etc/prisme/runtime-config.template.json \
  > /usr/share/nginx/html/config.json
