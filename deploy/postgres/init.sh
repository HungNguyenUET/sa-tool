#!/bin/bash
# Runs once, on first start of an empty volume.
# One PostgreSQL instance, one database + one owner role per service (database-per-service, ADR-001).
# Dev-only credentials: <service>_svc / <service>_svc.
set -euo pipefail

for svc in identity content media discovery; do
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres <<SQL
CREATE ROLE ${svc}_svc LOGIN PASSWORD '${svc}_svc';
CREATE DATABASE ${svc}_db OWNER ${svc}_svc;
REVOKE ALL ON DATABASE ${svc}_db FROM PUBLIC;
SQL
done

# unaccent needs superuser to install; discovery's Flyway migration then finds it present.
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname discovery_db -c "CREATE EXTENSION IF NOT EXISTS unaccent;"
