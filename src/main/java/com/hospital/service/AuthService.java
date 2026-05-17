package com.hospital.service;

import com.hospital.dto.AuthRequest;
import com.hospital.dto.AuthResponse;
import com.hospital.dto.RegisterRequest;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.model.Role;
import com.hospital.model.User;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import com.hospital.security.CustomUserDetails;
import com.hospital.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse authenticateUser(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtService.generateJwtToken(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        
        Long refId = null;
        if(role.equals("ROLE_PATIENT")) {
            Optional<Patient> p = patientRepository.findByEmail(userDetails.getUsername());
            if(p.isPresent()) refId = p.get().getId();
        } else if(role.equals("ROLE_DOCTOR")) {
            Optional<Doctor> d = doctorRepository.findByEmail(userDetails.getUsername());
            if(d.isPresent()) refId = d.get().getId();
        }

        return new AuthResponse(jwt, userDetails.getId(), userDetails.getUsername(), role, refId);
    }

    @Transactional
    public void registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already taken!");
        }

        Role roleEnum;
        try {
            roleEnum = Role.valueOf(request.getRole());
        } catch (IllegalArgumentException e) {
            roleEnum = Role.ROLE_PATIENT; // Default
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(roleEnum)
                .build();
        user = userRepository.save(user);

        if (roleEnum == Role.ROLE_PATIENT) {
            Patient patient = Patient.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .dob(request.getDob() != null && !request.getDob().isEmpty() ? LocalDate.parse(request.getDob()) : null)
                    .user(user)
                    .build();
            patientRepository.save(patient);
        } else if (roleEnum == Role.ROLE_DOCTOR) {
            Doctor doctor = Doctor.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .specialization(request.getSpecialization())
                    .user(user)
                    // Defaults for demo
                    .availableFrom(java.time.LocalTime.of(9, 0))
                    .availableTo(java.time.LocalTime.of(17, 0))
                    .build();
            doctorRepository.save(doctor);
        }
    }
}
