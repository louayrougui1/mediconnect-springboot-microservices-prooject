
package com.mediconnect.appointment_service.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentEventTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldProduceNotificationServiceExpectedJson() throws Exception {

        AppointmentEvent event = new AppointmentEvent(
                5L,
                1L,
                12L,
                LocalDateTime.parse("2026-12-09T09:00:00"),
                LocalDateTime.parse("2026-12-09T09:30:00"),
                "CREATED"
        );

        JsonNode json = objectMapper.readTree(event.toJson());

        assertEquals(5L, json.get("appointmentId").asLong());
        assertEquals(1L, json.get("patientId").asLong());
        assertEquals(12L, json.get("doctorId").asLong());

        assertEquals(
                "2026-12-09T09:00",
                json.get("startTime").asText().substring(0, 16)
        );

        assertEquals(
                "2026-12-09T09:30",
                json.get("endTime").asText().substring(0, 16)
        );

        assertEquals("CREATED", json.get("eventType").asText());

        assertEquals(6, json.size());
    }
}
