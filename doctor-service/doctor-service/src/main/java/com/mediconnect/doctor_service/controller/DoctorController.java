package com.mediconnect.doctor_service.controller;

import com.mediconnect.doctor_service.dto.CreateDoctorRequest;
import com.mediconnect.doctor_service.entity.Doctor;
import com.mediconnect.doctor_service.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("api/doctors")
    public List<Doctor> getDoctors() {
        return doctorService.getDoctors();
    }

    @GetMapping("/api/doctors/{id}")
    public Doctor getDoctorById(@PathVariable Long id) {
        return doctorService.getDoctorById(id);
    }

    @PostMapping("/api/doctors")
    public ResponseEntity<Doctor> createDoctor(
            @Valid @RequestBody CreateDoctorRequest request
    ) {
        Doctor doctor = doctorService.createDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(doctor);
    }

    @PutMapping("/api/doctors/{id}")
    public Doctor updateDoctor(
            @PathVariable Long id,
            @Valid @RequestBody CreateDoctorRequest request
    ) {
        return doctorService.updateDoctor(id, request);
    }
    @DeleteMapping("/api/doctors/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }

}
