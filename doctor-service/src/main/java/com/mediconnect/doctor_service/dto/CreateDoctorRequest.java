package com.mediconnect.doctor_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class CreateDoctorRequest {
    @NotNull
    private Long userId;

    @NotBlank
    private String name;

    @NotBlank
    private String specialty;

    @Email
    @NotBlank
    private String email;

    private String phone;

    private String bio;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal consultationFee;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }
}
