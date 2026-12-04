package com.programacion2.turnosyreservas.appointment.infrastructure.kafka.adapter;

import com.programacion2.turnosyreservas.appointment.application.exception.CatedraUnavailableException;
import com.programacion2.turnosyreservas.appointment.domain.ports.out.AppointmentPhonePublisherPort;
import com.programacion2.turnosyreservas.appointment.infrastructure.kafka.dto.AdditionalInformationSubmittedEvent;
import com.programacion2.turnosyreservas.shared.infrastructure.config.IntegrationProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaAppointmentPhonePublisher implements AppointmentPhonePublisherPort {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final IntegrationProperties integrationProperties;
    private final JsonMapper jsonMapper;

    public KafkaAppointmentPhonePublisher(KafkaTemplate<String, String> kafkaTemplate,
                                          IntegrationProperties integrationProperties,
                                          JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.integrationProperties = integrationProperties;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publishPhoneSubmitted(PhoneSubmission submission) {
        AdditionalInformationSubmittedEvent event = new AdditionalInformationSubmittedEvent(
                submission.eventId(),
                "AdditionalInformationSubmitted",
                submission.groupId(),
                submission.reservationProcessId(),
                submission.holdId(),
                submission.requestEventId(),
                new AdditionalInformationSubmittedEvent.Information(submission.phoneNumber()),
                submission.occurredAt(),
                1
        );
        try {
            String payload = jsonMapper.writeValueAsString(event);
            kafkaTemplate.send(integrationProperties.kafkaAppointmentPhoneTopic(), submission.reservationProcessId(), payload)
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception ex) {
            throw new CatedraUnavailableException("Could not publish phone submission to Kafka", ex);
        }
    }
}
