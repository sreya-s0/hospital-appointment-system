package com.hospital.service;

import com.hospital.dto.PatientRequest;
import com.hospital.model.Patient;

public interface PatientService {
    Patient registerPatient(PatientRequest request);
    Patient getPatient(Long id);
}
