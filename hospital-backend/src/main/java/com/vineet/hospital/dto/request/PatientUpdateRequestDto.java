package com.vineet.hospital.dto.request;

public record PatientUpdateRequestDto(
	    String gender,
	    String bloodGroup,
	    String emergencyContact
	) {}
