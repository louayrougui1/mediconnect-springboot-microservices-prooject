package com.mediconnect.doctor_service.service;

import com.mediconnect.doctor_service.dto.CreateDoctorRequest;
import com.mediconnect.doctor_service.entity.Doctor;
import com.mediconnect.doctor_service.exception.ResourceNotFoundException;
import com.mediconnect.doctor_service.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor createDoctor(CreateDoctorRequest request) {
        Doctor doctor = new Doctor();
        doctor.setUserId(request.getUserId());
        doctor.setName(request.getName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setBio(request.getBio());
        doctor.setConsultationFee(request.getConsultationFee());

        return doctorRepository.save(doctor);
    }
    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Doctor not found with id: " + id)
                );
    }

    public Doctor updateDoctor(Long id, CreateDoctorRequest request) {
        Doctor doctor = getDoctorById(id);

        doctor.setName(request.getName());
        doctor.setSpecialty(request.getSpecialty());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setBio(request.getBio());
        doctor.setConsultationFee(request.getConsultationFee());

        return doctorRepository.save(doctor);
    }
    public void deleteDoctor(Long id) {
        Doctor doctor = getDoctorById(id);
        doctorRepository.delete(doctor);
    }
}
