package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String name;
    
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String password;
    
    @NotBlank
    private String role; // "ROLE_PATIENT", "ROLE_DOCTOR", "ROLE_NURSE", "ROLE_ADMIN"
    
    // Additional fields for Patient or Doctor creation
    private String phone;
    private String dob;
    
    // For Doctor
    private String specialization;
}
