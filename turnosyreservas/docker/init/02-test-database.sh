#!/bin/sh
# Base de datos exclusiva para tests de integracion de TurnosYReservas (perfil `test`).
# Misma instancia PostgreSQL que CatalogAndSync, datos separados de desarrollo.
# La duena es el rol de la app, que crea el esquema `turnos` y ejecuta Flyway.
# Idempotente: sirve para aplicarla a mano sobre un volumen existente.
set -eu

TEST_DB_NAME="${TURNOS_TEST_DB_NAME:-turnosyreservas_test}"

if [ "$(psql -tAc "SELECT 1 FROM pg_database WHERE datname = '$TEST_DB_NAME'" \
        --username "$POSTGRES_USER" --dbname "$POSTGRES_DB")" = "1" ]; then
    echo "La base $TEST_DB_NAME ya existe; no se recrea."
else
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<SQL
CREATE DATABASE "$TEST_DB_NAME" OWNER "$TURNOS_DB_USER";
SQL
fi

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$TEST_DB_NAME" <<SQL
CREATE SCHEMA IF NOT EXISTS turnos AUTHORIZATION "$TURNOS_DB_USER";
SQL
