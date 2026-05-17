package com.hospital.service;

import com.hospital.dto.AppointmentRequest;
import com.hospital.dto.AppointmentResponse;
import com.hospital.exception.SlotNotAvailableException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private AppointmentRequest request;
    private Patient patient;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        request = new AppointmentRequest();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setApptDate(LocalDate.now().plusDays(1));
        request.setApptTime(LocalTime.of(10, 0));

        patient = Patient.builder().id(1L).name("John Doe").build();
        doctor = Doctor.builder().id(1L).name("Dr. Smith").build();
    }

    @Test
    void bookAppointment_success_returnsAppointment() {
        when(appointmentRepository.existsByDoctorIdAndApptDateAndApptTimeAndStatusNot(
                request.getDoctorId(), request.getApptDate(), request.getApptTime(), AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        Appointment savedAppointment = Appointment.builder()
                .id(1L).patient(patient).doctor(doctor)
                .apptDate(request.getApptDate()).apptTime(request.getApptTime())
                .status(AppointmentStatus.SCHEDULED).build();
                
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponse response = appointmentService.bookAppointment(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getPatientName());
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
    }

    @Test
    void bookAppointment_slotTaken_throwsException() {
        when(appointmentRepository.existsByDoctorIdAndApptDateAndApptTimeAndStatusNot(
                request.getDoctorId(), request.getApptDate(), request.getApptTime(), AppointmentStatus.CANCELLED))
                .thenReturn(true);

        assertThrows(SlotNotAvailableException.class, () -> appointmentService.bookAppointment(request));
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void cancelAppointment_success_statusChangedToCancelled() {
        Appointment appointment = Appointment.builder()
                .id(1L).status(AppointmentStatus.SCHEDULED).build();
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        appointmentService.cancelAppointment(1L);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
        verify(appointmentRepository, times(1)).save(appointment);
    }

    @Test
    void getByPatient_returnsListOfAppointments() {
        Appointment a1 = Appointment.builder().id(1L).patient(patient).doctor(doctor).build();
        Appointment a2 = Appointment.builder().id(2L).patient(patient).doctor(doctor).build();
        when(appointmentRepository.findByPatientIdOrderByApptDateDescApptTimeDesc(1L))
                .thenReturn(Arrays.asList(a1, a2));

        List<AppointmentResponse> list = appointmentService.getAppointmentsByPatient(1L);

        assertNotNull(list);
        assertEquals(2, list.size());
    }
}
