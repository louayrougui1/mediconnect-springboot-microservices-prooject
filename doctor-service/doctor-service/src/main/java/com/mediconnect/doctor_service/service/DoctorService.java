package com.mediconnect.doctor_service.service;

import com.mediconnect.doctor_service.dto.CreateDoctorRequest;
import com.mediconnect.doctor_service.dto.DoctorResponse;
import com.mediconnect.doctor_service.dto.UpdateDoctorRequest;
import com.mediconnect.doctor_service.entity.Doctor;
import com.mediconnect.doctor_service.exception.ConflictException;
import com.mediconnect.doctor_service.exception.ResourceNotFoundException;
import com.mediconnect.doctor_service.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getUserId(),
                doctor.getName(),
                doctor.getSpecialty(),
                doctor.getEmail(),
                doctor.getPhone(),
                doctor.getBio(),
                doctor.getConsultationFee()
        );
    }
    public List<DoctorResponse> getDoctors() {
        return doctorRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DoctorResponse  createDoctor(CreateDoctorRequest request) {
        Doctor doctor = new Doctor();
        doctor.setUserId(request.getUserId());
        doctor.setName(request.getName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setBio(request.getBio());
        doctor.setConsultationFee(request.getConsultationFee());
        if (doctorRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("This user already has a doctor profile");
        }

        Doctor savedDoctor =doctorRepository.save(doctor);
        return toResponse(savedDoctor);

    }
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor not found with id: " + id)
                );
    }
    public DoctorResponse getDoctorResponseById(Long id) {
        return toResponse(getDoctorById(id));
    }

    public DoctorResponse updateDoctor(Long id, UpdateDoctorRequest request) {
        Doctor doctor = getDoctorById(id);

        doctor.setName(request.getName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setBio(request.getBio());
        doctor.setConsultationFee(request.getConsultationFee());

        Doctor savedDoctor =doctorRepository.save(doctor);
        return toResponse(savedDoctor);
    }
    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctorById(id);

        doctorRepository.delete(doctor);

    }
}
