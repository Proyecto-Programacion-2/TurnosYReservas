package com.programacion2.turnosyreservas.appointment.domain.ports.out;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;

import java.util.List;
import java.util.Optional;

public interface AppointmentProcessRepositoryPort {
    AppointmentProcess save(AppointmentProcess process);

    Optional<AppointmentProcess> findByHoldId(String holdId);

    Optional<AppointmentProcess> findByReservationProcessId(String reservationProcessId);

    Optional<AppointmentProcess> findByReservationProcessIdAndUserId(String reservationProcessId, Long userId);

    Optional<AppointmentProcess> findByHoldIdAndUserId(String holdId, Long userId);

    List<AppointmentProcess> findByUserId(Long userId);
}
