package com.hospital.service;

import com.hospital.dto.DoctorResponse;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.Doctor;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorServiceImpl implements DoctorService {
    
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    public List<DoctorResponse> getAllDoctors(String specialization) {
        log.info("Fetching all doctors. Specialization filter: {}", specialization);
        try {
            List<Doctor> doctors;
            if (specialization != null && !specialization.isBlank()) {
                doctors = doctorRepository.findBySpecializationContainingIgnoreCase(specialization);
            } else {
                doctors = doctorRepository.findAll();
            }
            return doctors.stream().map(this::mapToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching doctors: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        log.info("Fetching available slots for doctorId: {} on date: {}", doctorId, date);
        try {
            Doctor doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
            
            List<Appointment> bookedAppointments = appointmentRepository.findByDoctorIdAndApptDate(doctorId, date);
            List<LocalTime> bookedTimes = bookedAppointments.stream()
                    .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                    .map(Appointment::getApptTime)
                    .collect(Collectors.toList());

            List<LocalTime> availableSlots = new ArrayList<>();
            LocalTime slot = doctor.getAvailableFrom();
            
            while (slot.isBefore(doctor.getAvailableTo())) {
                if (!bookedTimes.contains(slot)) {
                    availableSlots.add(slot);
                }
                slot = slot.plusMinutes(30);
            }
            
            return availableSlots;
        } catch (Exception e) {
            log.error("Error calculating slots: {}", e.getMessage());
            throw e;
        }
    }
    
    private DoctorResponse mapToResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .specialization(doctor.getSpecialization())
                .departmentName(doctor.getDepartment() != null ? doctor.getDepartment().getName() : null)
                .availableFrom(doctor.getAvailableFrom())
                .availableTo(doctor.getAvailableTo())
                .email(doctor.getEmail())
                .build();
    }
}
