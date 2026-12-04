package com.mediconnect.doctor_service.dto;

import java.math.BigDecimal;

public record DoctorResponse(
        Long id,
        Long userId,
        String name,
        String specialty,
        String email,
        String phone,
        String bio,
        BigDecimal consultationFee
) {}