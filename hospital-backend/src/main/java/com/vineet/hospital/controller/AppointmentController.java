package com.vineet.hospital.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vineet.hospital.dto.request.AppointmentBookRequestDto;
import com.vineet.hospital.dto.request.AppointmentRescheduleRequestDto;
import com.vineet.hospital.dto.response.AppointmentResponseDto;
import com.vineet.hospital.model.UserPrincipal;
import com.vineet.hospital.service.AppointmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

	@Autowired
    private AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDto> bookAppointment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AppointmentBookRequestDto request) {
        // Not an ownership check - patientUserId here identifies WHO is booking,
        // there's no existing resource to check permission against yet.
        AppointmentResponseDto booked = appointmentService.bookAppointment(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(booked);
    }

    @PreAuthorize("hasPermission(#appointmentId, 'Appointment', 'READ')")
    @GetMapping("/{appointmentId}")
    public ResponseEntity<AppointmentResponseDto> getAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(appointmentId));
    }

    @PreAuthorize("hasPermission(#appointmentId, 'Appointment', 'RESCHEDULE')")
    @PutMapping("/{appointmentId}/reschedule")
    public ResponseEntity<AppointmentResponseDto> rescheduleAppointment(
            @PathVariable Long appointmentId, @Valid @RequestBody AppointmentRescheduleRequestDto request) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(appointmentId, request));
    }
    
    @PreAuthorize("hasPermission(#appointmentId, 'Appointment', 'CANCEL')")
    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.noContent().build();
    }
    
    @PreAuthorize("hasPermission(#doctorId, 'Doctor', 'READ')")
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDto>> getDoctorAppointments(
            @PathVariable Long doctorId,
            @RequestParam(required = false) LocalDate date) {
        return ResponseEntity.ok(appointmentService.getAppointmentsForDoctor(doctorId, date));
    }
}