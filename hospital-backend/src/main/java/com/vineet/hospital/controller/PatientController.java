package com.vineet.hospital.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vineet.hospital.dto.request.PatientUpdateRequestDto;
import com.vineet.hospital.dto.response.AppointmentResponseDto;
import com.vineet.hospital.dto.response.PatientResponseDto;
import com.vineet.hospital.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PreAuthorize("hasPermission(#patientId, 'Patient', 'READ')")
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponseDto> getPatientById(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientService.getPatientById(patientId));
    }

    @PreAuthorize("hasPermission(#patientId, 'Patient', 'WRITE')")
    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponseDto> updatePatient(
            @PathVariable Long patientId, @Valid @RequestBody PatientUpdateRequestDto request) {
        return ResponseEntity.ok(patientService.updatePatient(patientId, request));
    }
    
    @PreAuthorize("hasPermission(#patientId, 'Patient', 'READ')")
    @GetMapping("/{patientId}/appointments")
    public ResponseEntity<List<AppointmentResponseDto>> getPatientAppointments(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientService.getAppointmentsForPatient(patientId));
    }
}