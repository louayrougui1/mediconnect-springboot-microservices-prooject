package com.mediconnect.appointment_service.dto;

import java.time.LocalDateTime;

public record DoctorAvailabilitySlotResponse(
        Long id,
        Long doctorId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean available
) {}