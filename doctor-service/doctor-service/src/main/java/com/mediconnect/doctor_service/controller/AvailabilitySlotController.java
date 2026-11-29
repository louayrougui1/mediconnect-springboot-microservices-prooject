package com.mediconnect.doctor_service.controller;

import com.mediconnect.doctor_service.dto.CreateAvailabilitySlotRequest;
import com.mediconnect.doctor_service.entity.AvailabilitySlot;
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
    public ResponseEntity<AvailabilitySlot> createAvailabilitySlot(
            @PathVariable Long doctorId,
            @Valid @RequestBody CreateAvailabilitySlotRequest request
    ) {
        AvailabilitySlot slot = availabilitySlotService.createAvailabilitySlot(doctorId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }
    @GetMapping
    public List<AvailabilitySlot> getAvailabilitySlots(
            @PathVariable Long doctorId
    ) {
        return availabilitySlotService.getAvailabilitySlots(doctorId);
    }
}