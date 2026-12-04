package com.programacion2.turnosyreservas.appointment.application.usecases;

import com.programacion2.turnosyreservas.appointment.domain.model.AppointmentProcess;
import com.programacion2.turnosyreservas.appointment.domain.ports.in.GetMyAppointmentsUseCase;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentProcessRepositoryPort;
import com.programacion2.turnosyreservas.identity.application.exception.InvalidCredentialsException;
import com.programacion2.turnosyreservas.identity.domain.model.AppUser;
import com.programacion2.turnosyreservas.identity.domain.ports.out.AppUserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetMyAppointmentsUseCaseImpl implements GetMyAppointmentsUseCase {

    private final AppUserRepositoryPort userRepository;
    private final AppointmentProcessRepositoryPort processRepository;

    public GetMyAppointmentsUseCaseImpl(AppUserRepositoryPort userRepository,
                                        AppointmentProcessRepositoryPort processRepository) {
        this.userRepository = userRepository;
        this.processRepository = processRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentProcess> get(String username) {
        AppUser user = userRepository.findByLogin(username.trim().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException());
        return processRepository.findByUserId(user.id());
    }
}
