# Build stage: one production build for every environment
FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npx ng build --configuration production

# Runtime stage: unprivileged nginx serves the app and proxies /api to the backend.
# The runtime configuration (config.json) is rendered from the environment at container start.
FROM nginxinc/nginx-unprivileged:1.31-alpine
COPY nginx/default.conf.template /etc/nginx/templates/default.conf.template
COPY nginx/security-headers.conf /etc/nginx/snippets/security-headers.conf
COPY --chmod=0755 nginx/40-write-runtime-config.sh /docker-entrypoint.d/40-write-runtime-config.sh
COPY runtime-config.template.json /etc/prisme/runtime-config.template.json
COPY --from=build --chown=nginx:nginx /app/dist/frontend/browser /usr/share/nginx/html
# The entrypoint writes config.json into the web root, so the (unprivileged) nginx user must own it
USER root
RUN chown nginx:nginx /usr/share/nginx/html
# Numeric id of the nginx user of the base image (non-root)
USER 101
EXPOSE 8080
