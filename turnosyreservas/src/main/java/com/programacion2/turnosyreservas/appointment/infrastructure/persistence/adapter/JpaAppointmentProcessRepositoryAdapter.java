package com.programacion2.turnosyreservas.appointment.infrastructure.persistence.adapter;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.mapper.AppointmentProcessPersistenceMapper;
import com.programacion2.turnosyreservas.appointment.infrastructure.persistence.repository.AppointmentProcessJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JpaAppointmentProcessRepositoryAdapter implements AppointmentProcessRepositoryPort {

    private final AppointmentProcessJpaRepository repository;
    private final AppointmentProcessPersistenceMapper mapper;

    public JpaAppointmentProcessRepositoryAdapter(AppointmentProcessJpaRepository repository,
                                                  AppointmentProcessPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public AppointmentProcess save(AppointmentProcess process) {
        return mapper.toDomain(repository.save(mapper.toEntity(process)));
    }

    @Override
    public Optional<AppointmentProcess> findByHoldId(String holdId) {
        return repository.findByHoldId(holdId).map(mapper::toDomain);
    }

    @Override
    public Optional<AppointmentProcess> findByReservationProcessId(String reservationProcessId) {
        return repository.findByReservationProcessId(reservationProcessId).map(mapper::toDomain);
    }

    @Override
    public Optional<AppointmentProcess> findByReservationProcessIdAndUserId(String reservationProcessId, Long userId) {
        return repository.findByReservationProcessIdAndUserId(reservationProcessId, userId).map(mapper::toDomain);
    }

    @Override
    public Optional<AppointmentProcess> findByHoldIdAndUserId(String holdId, Long userId) {
        return repository.findByHoldIdAndUserId(holdId, userId).map(mapper::toDomain);
    }

    @Override
    public List<AppointmentProcess> findByUserId(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(mapper::toDomain).toList();
    }
}
