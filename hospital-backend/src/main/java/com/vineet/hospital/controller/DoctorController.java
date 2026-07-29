package com.vineet.hospital.controller;

import java.time.LocalDate;
import java.util.List;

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


import com.vineet.hospital.dto.request.DoctorUpdateRequestDto;
import com.vineet.hospital.dto.request.SlotCreateRequestDto;
import com.vineet.hospital.dto.request.SlotGenerateRequestDto;
import com.vineet.hospital.dto.response.DoctorResponseDto;
import com.vineet.hospital.dto.response.SlotResponseDto;
import com.vineet.hospital.model.UserPrincipal;
import com.vineet.hospital.service.DoctorService;
import com.vineet.hospital.service.SlotService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    
    private final SlotService slotService;

    public DoctorController(DoctorService doctorService, SlotService slotService) {
        this.doctorService = doctorService;
        this.slotService = slotService;
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponseDto>> getAllDoctors(
            @RequestParam(required = false) String specialization) {
        return ResponseEntity.ok(doctorService.getAllDoctors(specialization));
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorResponseDto> getDoctorById(@PathVariable Long doctorId) {
        return ResponseEntity.ok(doctorService.getDoctorById(doctorId));
    }

    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<SlotResponseDto>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(doctorService.getAvailableSlots(doctorId, date));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{doctorId}")
    public ResponseEntity<DoctorResponseDto> updateDoctor(
            @PathVariable Long doctorId,
            @Valid @RequestBody DoctorUpdateRequestDto request) {
        return ResponseEntity.ok(doctorService.updateDoctor(doctorId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long doctorId) {
        doctorService.deleteDoctor(doctorId);
        return ResponseEntity.noContent().build();
    }
    
    //create an individual slot
    @PreAuthorize("hasPermission(#doctorId, 'Doctor', 'WRITE')")
    @PostMapping("/{doctorId}/slots")
    public ResponseEntity<SlotResponseDto> createSlot(
            @PathVariable Long doctorId, @Valid @RequestBody SlotCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(slotService.createSlot(doctorId, request));
    }

    @PreAuthorize("hasPermission(#doctorId, 'Doctor', 'WRITE')")
    @PostMapping("/{doctorId}/slots/generate")
    public ResponseEntity<List<SlotResponseDto>> generateSlots(
            @PathVariable Long doctorId, @Valid @RequestBody SlotGenerateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(slotService.generateSlots(doctorId, request));
    }

    @PreAuthorize("hasPermission(#doctorId, 'Doctor', 'WRITE')")
    @DeleteMapping("/{doctorId}/slots/{slotId}")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long doctorId, @PathVariable Long slotId) {
        slotService.deleteSlot(doctorId, slotId);
        return ResponseEntity.noContent().build();
    }

}