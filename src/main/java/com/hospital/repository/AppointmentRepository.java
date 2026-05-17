package com.hospital.repository;

import com.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByApptDateDescApptTimeDesc(Long patientId);
    
    List<Appointment> findByDoctorIdAndApptDate(Long doctorId, LocalDate apptDate);
    
    boolean existsByDoctorIdAndApptDateAndApptTimeAndStatusNot(Long doctorId, LocalDate apptDate, LocalTime apptTime, com.hospital.model.AppointmentStatus status);
}
