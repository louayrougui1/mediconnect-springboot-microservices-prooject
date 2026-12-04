package com.mediconnect.appointment_service.repository;

import com.mediconnect.appointment_service.entity.Appointment;
import com.mediconnect.appointment_service.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    boolean existsByAvailabilitySlotIdAndStatus(
            Long availabilitySlotId,
            AppointmentStatus status
    );
    List<Appointment> findByPatientIdAndStatus(
            Long patientId,
            AppointmentStatus status
    );
}
