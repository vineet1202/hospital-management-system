package com.vineet.hospital.service;

import java.time.LocalDate;
import java.util.List;

import com.vineet.hospital.dto.request.AppointmentBookRequestDto;
import com.vineet.hospital.dto.request.AppointmentRescheduleRequestDto;
import com.vineet.hospital.dto.response.AppointmentResponseDto;

public interface AppointmentService {
    AppointmentResponseDto bookAppointment(Long patientUserId, AppointmentBookRequestDto request);
    AppointmentResponseDto getAppointmentById(Long appointmentId);
    AppointmentResponseDto rescheduleAppointment(Long appointmentId, AppointmentRescheduleRequestDto request);
    void cancelAppointment(Long appointmentId);
    List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId, LocalDate date);
}