#!/usr/bin/env bash
set -euo pipefail

service_databases=(
  event_service
  booking_service
  payment_service
  notification_service
)

for database in "${service_databases[@]}"; do
  psql --username "${POSTGRES_USER}" --dbname "${POSTGRES_DB}" --set database="${database}" --set owner="${POSTGRES_USER}" <<-SQL
    CREATE DATABASE :"database" OWNER :"owner";
SQL

  psql --username "${POSTGRES_USER}" --dbname "${database}" <<-SQL
    CREATE EXTENSION IF NOT EXISTS pgcrypto;
SQL
done
