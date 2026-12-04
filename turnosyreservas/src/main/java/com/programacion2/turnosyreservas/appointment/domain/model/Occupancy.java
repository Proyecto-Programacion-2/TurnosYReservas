package com.programacion2.turnosyreservas.appointment.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Ocupacion informada por la catedra para un slot.
 * expiresAt solo aplica a HELD. Normalizacion y reglas de prevalencia se hacen
 * en el caso de uso (IR §8).
 *
 * TODO: cuando se modele la maquina de estados local, persistir/procesar estas
 * ocupaciones para no depender de una consulta remota en cada flujo de reserva.
 */
public record Occupancy(
        LocalDate date,
        LocalTime startTime,
        OccupancyStatus status,
        Instant expiresAt
) {
}
