package com.mediconnect.doctor_service.service;

import com.mediconnect.doctor_service.dto.CreateAvailabilitySlotRequest;
import com.mediconnect.doctor_service.entity.AvailabilitySlot;
import com.mediconnect.doctor_service.exception.ConflictException;
import com.mediconnect.doctor_service.repository.AvailabilitySlotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public AvailabilitySlot createAvailabilitySlot(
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


        return availabilitySlotRepository.save(slot);
    }
    public List<AvailabilitySlot> getAvailabilitySlots(Long doctorId) {
        doctorService.getDoctorById(doctorId);

        return availabilitySlotRepository.findByDoctorId(doctorId);
    }
}