package com.hospital.service;

import com.hospital.dto.PatientRequest;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {
    
    private final PatientRepository patientRepository;

    @Override
    public Patient registerPatient(PatientRequest request) {
        log.info("Registering new patient with email: {}", request.getEmail());
        try {
            Optional<Patient> existing = patientRepository.findByEmail(request.getEmail());
            if (existing.isPresent()) {
                log.info("Patient with email {} already exists, returning existing.", request.getEmail());
                return existing.get();
            }
            Patient patient = Patient.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .dob(request.getDob())
                    .build();
            return patientRepository.save(patient);
        } catch (Exception e) {
            log.error("Error registering patient: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Patient getPatient(Long id) {
        log.info("Fetching patient with id: {}", id);
        try {
            return patientRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        } catch (Exception e) {
            log.error("Error fetching patient: {}", e.getMessage());
            throw e;
        }
    }
}
