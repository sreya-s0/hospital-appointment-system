package com.hospital.service;

import com.hospital.dto.AppointmentRequest;
import com.hospital.dto.AppointmentResponse;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.exception.SlotNotAvailableException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        log.info("Attempting to book appointment for patientId: {} with doctorId: {} at {} {}",
                request.getPatientId(), request.getDoctorId(), request.getApptDate(), request.getApptTime());
        try {
            boolean slotTaken = appointmentRepository.existsByDoctorIdAndApptDateAndApptTimeAndStatusNot(
                    request.getDoctorId(), request.getApptDate(), request.getApptTime(), AppointmentStatus.CANCELLED);

            if (slotTaken) {
                throw new SlotNotAvailableException("The selected time slot is already taken.");
            }

            Patient patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
            Doctor doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

            Appointment appointment = Appointment.builder()
                    .patient(patient)
                    .doctor(doctor)
                    .apptDate(request.getApptDate())
                    .apptTime(request.getApptTime())
                    .status(AppointmentStatus.SCHEDULED)
                    .notes(request.getNotes())
                    .build();

            appointment = appointmentRepository.save(appointment);
            log.info("Successfully booked appointment with id: {}", appointment.getId());
            return mapToResponse(appointment);
        } catch (SlotNotAvailableException | ResourceNotFoundException e) {
            log.error("Failed to book appointment: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during booking: ", e);
            throw e;
        }
    }

    @Override
    public AppointmentResponse getAppointment(Long id) {
        log.info("Fetching appointment with id: {}", id);
        try {
            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
            return mapToResponse(appointment);
        } catch (Exception e) {
            log.error("Error fetching appointment: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<AppointmentResponse> getAppointmentsByPatient(Long patientId) {
        log.info("Fetching appointments for patientId: {}", patientId);
        try {
            List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByApptDateDescApptTimeDesc(patientId);
            return appointments.stream().map(this::mapToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching patient appointments: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<AppointmentResponse> getAppointmentsByDoctor(Long doctorId) {
        log.info("Fetching appointments for doctorId: {}", doctorId);
        try {
            // Using findAll for simplicity in demo, in real world we'd use a custom repository method
            List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getDoctor().getId().equals(doctorId))
                .collect(Collectors.toList());
            return appointments.stream().map(this::mapToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching doctor appointments: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public List<AppointmentResponse> getAllAppointments() {
        log.info("Fetching all appointments for nurse/admin");
        try {
            return appointmentRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching all appointments: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    @Transactional
    public void cancelAppointment(Long id) {
        log.info("Cancelling appointment with id: {}", id);
        try {
            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
            appointment.setStatus(AppointmentStatus.CANCELLED);
            appointmentRepository.save(appointment);
            log.info("Appointment {} cancelled successfully", id);
        } catch (Exception e) {
            log.error("Error cancelling appointment: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    @Transactional
    public void completeAppointment(Long id) {
        log.info("Marking appointment with id: {} as completed", id);
        try {
            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
            log.info("Appointment {} completed successfully", id);
        } catch (Exception e) {
            log.error("Error completing appointment: {}", e.getMessage());
            throw e;
        }
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getName())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getName())
                .apptDate(appointment.getApptDate())
                .apptTime(appointment.getApptTime())
                .status(appointment.getStatus())
                .notes(appointment.getNotes())
                .build();
    }
}
