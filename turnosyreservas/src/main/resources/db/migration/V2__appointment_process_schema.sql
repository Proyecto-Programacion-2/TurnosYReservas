-- Estado local de procesos de reserva (hold/confirm/telefono/resultado/cancelacion).
-- La catedra es la fuente autoritativa; esta tabla refleja el estado conocido por
-- TurnosYReservas para ownership local, idempotencia operativa y UI.

CREATE TABLE IF NOT EXISTS turnos.appointment_process (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES turnos.app_user (id),
    external_patient_id VARCHAR(100) NOT NULL,
    professional_id BIGINT NOT NULL,
    appointment_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME,
    hold_id VARCHAR(100),
    reservation_process_id VARCHAR(100),
    reservation_id BIGINT,
    status VARCHAR(40) NOT NULL,
    expires_at TIMESTAMPTZ,
    patient_first_name VARCHAR(100),
    patient_last_name VARCHAR(100),
    patient_phone VARCHAR(30),
    last_request_event_id VARCHAR(128),
    last_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_appointment_process_reservation_process_id UNIQUE (reservation_process_id)
);

CREATE INDEX IF NOT EXISTS idx_appointment_process_user_id ON turnos.appointment_process (user_id);
CREATE INDEX IF NOT EXISTS idx_appointment_process_hold_id ON turnos.appointment_process (hold_id);
CREATE INDEX IF NOT EXISTS idx_appointment_process_status ON turnos.appointment_process (status);

-- Idempotencia de eventos Kafka de catedra (al menos una vez).
CREATE TABLE IF NOT EXISTS turnos.processed_appointment_event (
    event_id VARCHAR(128) PRIMARY KEY,
    event_type VARCHAR(100),
    reservation_process_id VARCHAR(100),
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_processed_appointment_event_process
    ON turnos.processed_appointment_event (reservation_process_id);
