package com.vineet.hospital.service;

import java.time.LocalDate;
import java.util.List;

import com.vineet.hospital.dto.request.DoctorUpdateRequestDto;
import com.vineet.hospital.dto.response.DoctorResponseDto;
import com.vineet.hospital.dto.response.SlotResponseDto;

public interface DoctorService {
	 
	 List<DoctorResponseDto> getAllDoctors(String specialization);
	 DoctorResponseDto getDoctorById(Long doctorId);
	 List<SlotResponseDto> getAvailableSlots(Long doctorId, LocalDate date);
	 DoctorResponseDto updateDoctor(Long doctorId, DoctorUpdateRequestDto request);
	 void deleteDoctor(Long doctorId);
	
}
