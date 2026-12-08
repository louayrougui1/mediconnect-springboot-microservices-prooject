package com.mediconnect.doctor_service.repository;

import com.mediconnect.doctor_service.entity.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilitySlotRepository
        extends JpaRepository<AvailabilitySlot, Long> {
    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    boolean existsByDoctorIdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId,
            Long slotId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );

    List<AvailabilitySlot> findByDoctorId(Long doctorId);

    @Modifying
    @Query("""
    UPDATE AvailabilitySlot s
    SET s.available = false
    WHERE s.id = :slotId
      AND s.doctor.id = :doctorId
      AND s.available = true
    """)
    int reserveSlot(
            @Param("doctorId") Long doctorId,
            @Param("slotId") Long slotId
    );


    @Modifying
    @Query("""
    UPDATE AvailabilitySlot s
    SET s.available = true
    WHERE s.id = :slotId
      AND s.doctor.id = :doctorId
    """)
    int releaseSlot(
            @Param("doctorId") Long doctorId,
            @Param("slotId") Long slotId
    );
}
