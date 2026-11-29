package com.mediconnect.doctor_service.repository;

import com.mediconnect.doctor_service.entity.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilitySlotRepository
        extends JpaRepository<AvailabilitySlot, Long> {
    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    List<AvailabilitySlot> findByDoctorId(Long doctorId);
}
