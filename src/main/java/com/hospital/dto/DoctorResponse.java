package com.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class DoctorResponse {
    private Long id;
    private String name;
    private String specialization;
    private String departmentName;
    private LocalTime availableFrom;
    private LocalTime availableTo;
    private String email;
}
