package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.repository;

import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.entity.AppointmentProcessEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentProcessJpaRepository extends JpaRepository<AppointmentProcessEntity, Long> {
    Optional<AppointmentProcessEntity> findByHoldId(String holdId);
    Optional<AppointmentProcessEntity> findByReservationProcessId(String reservationProcessId);
    Optional<AppointmentProcessEntity> findByReservationProcessIdAndUserId(String reservationProcessId, Long userId);
    Optional<AppointmentProcessEntity> findByHoldIdAndUserId(String holdId, Long userId);
    List<AppointmentProcessEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
}
