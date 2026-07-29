package com.vineet.hospital.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vineet.hospital.dto.request.DoctorRegisterRequestDto;
import com.vineet.hospital.dto.request.LoginRequestDto;
import com.vineet.hospital.dto.request.PatientRegisterRequestDto;
import com.vineet.hospital.dto.response.AuthResponseDto;
import com.vineet.hospital.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@Autowired
	private AuthService authService;
	
	@PostMapping("/register/patient")
    public ResponseEntity<AuthResponseDto> registerPatient(@Valid @RequestBody PatientRegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerPatient(request));
    }

    @PostMapping("/register/doctor")
    public ResponseEntity<AuthResponseDto> registerDoctor(@Valid @RequestBody DoctorRegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerDoctor(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
