-- Esquema de identidad de usuarios KMP (TurnosYReservas).
-- Modelo simple en esquema `turnos`, compatible en campos observables con JHipster.
-- El esquema `turnos` lo crea el bootstrap/admin; Flyway solo crea tablas.

CREATE TABLE turnos.app_user (
    id                   BIGSERIAL PRIMARY KEY,
    login                VARCHAR(50)  NOT NULL,
    password_hash        VARCHAR(60)  NOT NULL,
    first_name           VARCHAR(50)  NOT NULL,
    last_name            VARCHAR(50)  NOT NULL,
    email                VARCHAR(191),
    image_url            VARCHAR(256),
    lang_key             VARCHAR(10)  NOT NULL DEFAULT 'es',
    activated            BOOLEAN      NOT NULL DEFAULT TRUE,
    external_patient_id  UUID         NOT NULL,
    created_by           VARCHAR(50)  NOT NULL DEFAULT 'system',
    created_date         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_modified_by     VARCHAR(50),
    last_modified_date   TIMESTAMPTZ,
    CONSTRAINT uk_app_user_login UNIQUE (login),
    CONSTRAINT uk_app_user_email UNIQUE (email),
    CONSTRAINT uk_app_user_external_patient_id UNIQUE (external_patient_id)
);

CREATE TABLE turnos.app_user_authority (
    user_id        BIGINT      NOT NULL,
    authority_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, authority_name),
    CONSTRAINT fk_app_user_authority_user
        FOREIGN KEY (user_id) REFERENCES turnos.app_user (id) ON DELETE CASCADE
);

CREATE INDEX idx_app_user_login ON turnos.app_user (login);
