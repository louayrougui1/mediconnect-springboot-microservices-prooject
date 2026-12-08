
package com.mediconnect.appointment_service.messaging;

import java.time.LocalDateTime;

public record AppointmentEvent(
        Long appointmentId,
        Long patientId,
        Long doctorId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String eventType
) {
    public String toJson() {
        return """
                {
                  "appointmentId": %d,
                  "patientId": %d,
                  "doctorId": %d,
                  "startTime": "%s",
                  "endTime": "%s",
                  "eventType": "%s"
                }
                """.formatted(
                appointmentId, patientId, doctorId,
                startTime, endTime, eventType
        );
    }
}
