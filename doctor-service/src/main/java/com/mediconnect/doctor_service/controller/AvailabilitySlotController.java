package com.mediconnect.doctor_service.controller;

import com.mediconnect.doctor_service.dto.AvailabilitySlotResponse;
import com.mediconnect.doctor_service.dto.CreateAvailabilitySlotRequest;
import com.mediconnect.doctor_service.service.AvailabilitySlotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors/{doctorId}/availability")
public class AvailabilitySlotController {

    private final AvailabilitySlotService availabilitySlotService;

    public AvailabilitySlotController(AvailabilitySlotService availabilitySlotService) {
        this.availabilitySlotService = availabilitySlotService;
    }

    @PostMapping
    public ResponseEntity<AvailabilitySlotResponse> createAvailabilitySlot(
            @PathVariable Long doctorId,
            @Valid @RequestBody CreateAvailabilitySlotRequest request
    ) {
        AvailabilitySlotResponse slot = availabilitySlotService.createAvailabilitySlot(doctorId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }
    @PutMapping("/{slotId}")
    public ResponseEntity<AvailabilitySlotResponse> updateAvailabilitySlot(
            @PathVariable Long doctorId,
            @PathVariable Long slotId,
            @Valid @RequestBody CreateAvailabilitySlotRequest request) {

        AvailabilitySlotResponse slot= availabilitySlotService.updateAvailabilitySlot(
                doctorId, slotId, request);
        return ResponseEntity.status(HttpStatus.OK).body(slot);

    }

    @GetMapping
    public List<AvailabilitySlotResponse> getAvailabilitySlots(
            @PathVariable Long doctorId
    ) {
        return availabilitySlotService.getAvailabilitySlots(doctorId);
    }

    @DeleteMapping("/{slotId}")
    public ResponseEntity<Void> deleteAvailabilitySlot(
            @PathVariable Long doctorId,
            @PathVariable Long slotId) {

        availabilitySlotService.deleteAvailabilitySlot(doctorId, slotId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{slotId}/reserve")
    public ResponseEntity<Void> reserveAvailabilitySlot(
            @PathVariable Long doctorId,
            @PathVariable Long slotId
    ) {
        availabilitySlotService.reserveAvailabilitySlot(doctorId, slotId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{slotId}/release")
    public ResponseEntity<Void> releaseAvailabilitySlot(
            @PathVariable Long doctorId,
            @PathVariable Long slotId
    ) {
        availabilitySlotService.releaseAvailabilitySlot(doctorId, slotId);
        return ResponseEntity.noContent().build();
    }
}