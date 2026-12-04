
package com.mediconnect.appointment_service.dto;

import com.mediconnect.appointment_service.entity.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        Long doctorId,
        Long availabilitySlotId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        AppointmentStatus status,
        LocalDateTime createdAt
) {}
