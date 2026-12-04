package com.mediconnect.doctor_service.dto;

import java.time.LocalDateTime;

public record AvailabilitySlotResponse(
        Long id,
        Long doctorId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean available
) {}