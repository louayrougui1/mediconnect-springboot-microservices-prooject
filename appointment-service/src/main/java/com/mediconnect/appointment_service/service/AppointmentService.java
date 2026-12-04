
package com.mediconnect.appointment_service.service;

import com.mediconnect.appointment_service.dto.AppointmentResponse;
import com.mediconnect.appointment_service.dto.CreateAppointmentRequest;
import com.mediconnect.appointment_service.dto.DoctorAvailabilitySlotResponse;
import com.mediconnect.appointment_service.entity.Appointment;
import com.mediconnect.appointment_service.entity.AppointmentStatus;
import com.mediconnect.appointment_service.exception.ConflictException;
import com.mediconnect.appointment_service.exception.ExternalServiceException;
import com.mediconnect.appointment_service.exception.ResourceNotFoundException;
import com.mediconnect.appointment_service.repository.AppointmentRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final RestClient restClient;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
        this.restClient = RestClient.create("http://localhost:8080");
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAvailabilitySlotId(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus(),
                appointment.getCreatedAt()
        );
    }

    private RuntimeException handleDoctorServiceError(RestClientException exception) {

        if (exception instanceof RestClientResponseException responseException) {

            int status = responseException.getStatusCode().value();

            if (status == 404) {
                return new ResourceNotFoundException(
                        "Doctor or availability slot not found"
                );
            }

            if (status == 409) {
                return new ConflictException(
                        "Availability slot conflict"
                );
            }
        }

        return new ExternalServiceException(
                "Could not communicate with Doctor Service"
        );
    }

    private List<DoctorAvailabilitySlotResponse> getDoctorSlots(Long doctorId) {

        try {
            return restClient.get()
                    .uri("/api/doctors/{doctorId}/availability", doctorId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

        } catch (RestClientException exception) {
            throw handleDoctorServiceError(exception);
        }
    }

    private void reserveSlot(Long doctorId, Long slotId) {

        try {
            restClient.post()
                    .uri("/api/doctors/{doctorId}/availability/{slotId}/reserve",
                            doctorId,
                            slotId
                    )
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {
            throw handleDoctorServiceError(exception);
        }
    }

    private void releaseSlot(Long doctorId, Long slotId) {
        try {
            restClient.post()
                    .uri("/api/doctors/{doctorId}/availability/{slotId}/release",
                            doctorId, slotId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {
            throw handleDoctorServiceError(exception);
        }
    }

    public AppointmentResponse bookAppointment(CreateAppointmentRequest request) {

        boolean alreadyBooked = appointmentRepository
                .existsByAvailabilitySlotIdAndStatus(
                        request.getAvailabilitySlotId(),
                        AppointmentStatus.BOOKED
                );

        if (alreadyBooked) {
            throw new ConflictException("This slot is already booked");
        }

        DoctorAvailabilitySlotResponse slot = getDoctorSlots(request.getDoctorId())
                .stream()
                .filter(s -> s.id().equals(request.getAvailabilitySlotId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Availability slot not found"));

        // Atomically reserve the slot in Doctor Service.
        reserveSlot(request.getDoctorId(), request.getAvailabilitySlotId());

        Appointment appointment = new Appointment();
        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setAvailabilitySlotId(request.getAvailabilitySlotId());
        appointment.setStartTime(slot.startTime());
        appointment.setEndTime(slot.endTime());
        appointment.setStatus(AppointmentStatus.BOOKED);

        try {
            return toResponse(appointmentRepository.saveAndFlush(appointment));
        } catch (RuntimeException ex) {
            // If saving fails, try to release the slot.
            try {
                releaseSlot(request.getDoctorId(), request.getAvailabilitySlotId());
            } catch (RuntimeException releaseException) {
                ex.addSuppressed(releaseException);
            }

            throw ex;
        }
    }

    public AppointmentResponse getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        return toResponse(appointment);
    }

    public List<AppointmentResponse> getPatientAppointments(
            Long patientId,
            AppointmentStatus status) {

        List<Appointment> appointments;

        if (status == null) {
            appointments = appointmentRepository.findByPatientId(patientId);
        } else {
            appointments = appointmentRepository.findByPatientIdAndStatus(
                    patientId,
                    status
            );
        }

        return appointments.stream()
                .map(this::toResponse)
                .toList();
    }

    public AppointmentResponse cancelAppointment(Long id) {

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return toResponse(appointment);
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        Appointment cancelledAppointment =
                appointmentRepository.saveAndFlush(appointment);

        releaseSlot(
                appointment.getDoctorId(),
                appointment.getAvailabilitySlotId()
        );

        return toResponse(cancelledAppointment);
    }
}
