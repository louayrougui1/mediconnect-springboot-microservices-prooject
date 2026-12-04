package com.mediconnect.doctor_service.service;

import com.mediconnect.doctor_service.dto.AvailabilitySlotResponse;
import com.mediconnect.doctor_service.dto.CreateAvailabilitySlotRequest;
import com.mediconnect.doctor_service.entity.AvailabilitySlot;
import com.mediconnect.doctor_service.exception.ConflictException;
import com.mediconnect.doctor_service.exception.ResourceNotFoundException;
import com.mediconnect.doctor_service.repository.AvailabilitySlotRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AvailabilitySlotService {

    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final DoctorService doctorService;

    public AvailabilitySlotService(
            AvailabilitySlotRepository availabilitySlotRepository,
            DoctorService doctorService
    ) {
        this.availabilitySlotRepository = availabilitySlotRepository;
        this.doctorService = doctorService;
    }


    private AvailabilitySlotResponse toResponse(AvailabilitySlot slot) {
        return new AvailabilitySlotResponse(
                slot.getId(),
                slot.getDoctor().getId(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.isAvailable()
        );
    }

    public AvailabilitySlotResponse createAvailabilitySlot(
            Long doctorId,
            CreateAvailabilitySlotRequest request
    ) {
        var doctor = doctorService.getDoctorById(doctorId);
        boolean overlaps = availabilitySlotRepository
                .existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctorId,
                        request.getEndTime(),
                        request.getStartTime()
                );

        if (overlaps) {
            throw new ConflictException(
                    "This doctor already has an overlapping availability slot"
            );
        }

        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setDoctor(doctor);


        AvailabilitySlot savedAvailability= availabilitySlotRepository.save(slot);
        return toResponse(savedAvailability);
    }

    public AvailabilitySlotResponse updateAvailabilitySlot(
            Long doctorId,
            Long slotId,
            CreateAvailabilitySlotRequest request
    ) {
        doctorService.getDoctorById(doctorId);


        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId).orElseThrow(
                () -> new ResourceNotFoundException("Availability slot not found")
        );

        boolean overlaps = availabilitySlotRepository
                .existsByDoctorIdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctorId, slotId, request.getEndTime(), request.getStartTime());




        if(!Objects.equals(slot.getDoctor().getId(), doctorId)){
            throw new ResourceNotFoundException("Availability slot not found");
        }

        if (overlaps) {
            throw new ConflictException(
                    "This doctor already has an overlapping availability slot"
            );
        }
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());


        AvailabilitySlot updatedAvailability= availabilitySlotRepository.save(slot);
        return toResponse(updatedAvailability);
    }


    public List<AvailabilitySlotResponse> getAvailabilitySlots(Long doctorId) {
        doctorService.getDoctorById(doctorId);

        return availabilitySlotRepository.findByDoctorId(doctorId).stream()
                .map(this::toResponse)
                .toList();
    }
    public void deleteAvailabilitySlot(Long doctorId, Long slotId) {

        doctorService.getDoctorById(doctorId);

        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Availability slot not found"));

        if (!slot.getDoctor().getId().equals(doctorId)) {
            throw new ResourceNotFoundException(
                    "Availability slot does not belong to this doctor");
        }

        availabilitySlotRepository.delete(slot);
    }

    @Transactional
    public void reserveAvailabilitySlot(Long doctorId, Long slotId) {

        int updatedRows = availabilitySlotRepository.reserveSlot(doctorId, slotId);

        if (updatedRows == 0) {
            throw new ConflictException(
                    "Availability slot is not available or does not belong to this doctor"
            );
        }
    }

    @Transactional
    public void releaseAvailabilitySlot(Long doctorId, Long slotId) {

        int updatedRows = availabilitySlotRepository.releaseSlot(doctorId, slotId);

        if (updatedRows == 0) {
            throw new ConflictException(
                    "Availability slot is already available or does not belong to this doctor"
            );
        }
    }


}