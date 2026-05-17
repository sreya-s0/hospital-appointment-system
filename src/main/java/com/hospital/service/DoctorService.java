package com.hospital.service;

import com.hospital.dto.DoctorResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface DoctorService {
    List<DoctorResponse> getAllDoctors(String specialization);
    List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date);
}
