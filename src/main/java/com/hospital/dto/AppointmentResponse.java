package com.hospital.dto;

import com.hospital.model.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private LocalDate apptDate;
    private LocalTime apptTime;
    private AppointmentStatus status;
    private String notes;
}
