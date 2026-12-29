#!/usr/bin/env bash
set -e
[ -f .env ] && exit 0
rnd() { head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 24; }
cp .env.example .env
sed -i "s/^DB_PASSWORD=.*/DB_PASSWORD=$(rnd)/; s/^APP_PASSWORD=.*/APP_PASSWORD=$(rnd)/; s/^INGEST_TOKEN=.*/INGEST_TOKEN=$(rnd)/" .env
echo "Generated .env. Your login: user 'admin', password is APP_PASSWORD in .env (run: grep APP_PASSWORD .env)"
