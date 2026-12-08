
package com.mediconnect.appointment_service.controller;

import com.mediconnect.appointment_service.dto.AppointmentResponse;
import com.mediconnect.appointment_service.dto.CreateAppointmentRequest;
import com.mediconnect.appointment_service.entity.AppointmentStatus;
import com.mediconnect.appointment_service.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody CreateAppointmentRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long patientId = jwt.getClaim("userId");

        // Ensure the patient books for themselves
        request.setPatientId(patientId);

        AppointmentResponse response =
                appointmentService.bookAppointment(request, jwt.getTokenValue());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointment(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long patientId = jwt.getClaim("userId");

        return ResponseEntity.ok(
                appointmentService.getAppointment(id, patientId)
        );
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponse>> getPatientAppointments(
            @PathVariable Long patientId,
            @RequestParam(required = false) AppointmentStatus status,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long authenticatedPatientId = jwt.getClaim("userId");

        if (!patientId.equals(authenticatedPatientId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                appointmentService.getPatientAppointments(patientId, status)
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) throws Exception {
        Long patientId = jwt.getClaim("userId");

        return ResponseEntity.ok(
                appointmentService.cancelAppointment(
                        id,
                        patientId,
                        jwt.getTokenValue()
                )
        );
    }
}
