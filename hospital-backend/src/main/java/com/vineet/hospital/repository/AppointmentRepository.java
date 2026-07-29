package com.vineet.hospital.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vineet.hospital.model.Appointment;
import com.vineet.hospital.model.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdAndSlot_SlotDate(Long doctorId, LocalDate date);
    List<Appointment> findByPatientId(Long patientId);
    boolean existsBySlotIdAndStatus(Long slotId, AppointmentStatus status);
}
