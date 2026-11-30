#!/bin/sh
# Bootstrap de rol/esquema para TurnosYReservas. Corre UNA SOLA VEZ al inicializar
# el volumen. El rol de la app NO es superusuario y NO puede crear otros esquemas:
# solo es dueno de `turnos`.
set -eu

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<SQL
DO \$\$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = '${TURNOS_DB_USER}') THEN
        CREATE ROLE "${TURNOS_DB_USER}" LOGIN PASSWORD '${TURNOS_DB_PASSWORD}'
            NOSUPERUSER NOCREATEDB NOCREATEROLE;
    END IF;
END
\$\$;
CREATE SCHEMA IF NOT EXISTS turnos AUTHORIZATION "${TURNOS_DB_USER}";
SQL
