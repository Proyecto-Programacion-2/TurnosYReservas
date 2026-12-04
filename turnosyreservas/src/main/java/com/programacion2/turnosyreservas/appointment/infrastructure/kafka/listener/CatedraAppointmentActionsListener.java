package com.programacion2.turnosyreservas.appointment.infrastructure.kafka.listener;

import com.programacion2.turnosyreservas.appointment.domain.ports.in.HandleCatedraAppointmentEventUseCase;
import com.programacion2.turnosyreservas.appointment.infrastructure.kafka.config.KafkaAppointmentConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
public class CatedraAppointmentActionsListener {

    private static final Logger log = LoggerFactory.getLogger(CatedraAppointmentActionsListener.class);

    private final HandleCatedraAppointmentEventUseCase useCase;

    public CatedraAppointmentActionsListener(HandleCatedraAppointmentEventUseCase useCase) {
        this.useCase = useCase;
    }

    @KafkaListener(
            topics = "${integration.kafka-appointment-actions-topic}",
            groupId = "${integration.kafka-consumer-group-id}",
            containerFactory = KafkaAppointmentConsumerConfig.APPOINTMENT_LISTENER_FACTORY
    )
    public void onMessage(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        String context = "appointment-action partition=" + record.partition() + " offset=" + record.offset();
        try {
            useCase.handle(record.value(), context);
        } catch (RuntimeException ex) {
            log.error("{} failed: {}", context, ex.getMessage());
            log.debug("Appointment action processing failure", ex);
        } finally {
            acknowledgment.acknowledge();
        }
    }
}
