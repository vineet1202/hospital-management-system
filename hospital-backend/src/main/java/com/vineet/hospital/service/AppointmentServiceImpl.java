package com.vineet.hospital.service;


import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.vineet.hospital.dto.request.AppointmentBookRequestDto;
import com.vineet.hospital.dto.request.AppointmentRescheduleRequestDto;
import com.vineet.hospital.dto.response.AppointmentResponseDto;
import com.vineet.hospital.exception.InvalidRequestException;
import com.vineet.hospital.exception.ResourceNotFoundException;
import com.vineet.hospital.exception.SlotNotAvailableException;
import com.vineet.hospital.model.Appointment;
import com.vineet.hospital.model.AppointmentStatus;
import com.vineet.hospital.model.Doctor;
import com.vineet.hospital.model.Patient;
import com.vineet.hospital.model.Role;
import com.vineet.hospital.model.Slot;
import com.vineet.hospital.model.SlotStatus;
import com.vineet.hospital.model.User;
import com.vineet.hospital.repository.AppointmentRepository;
import com.vineet.hospital.repository.DoctorRepository;
import com.vineet.hospital.repository.PatientRepository;
import com.vineet.hospital.repository.SlotRepository;
import com.vineet.hospital.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

	@Autowired    
	private AppointmentRepository appointmentRepository;
	@Autowired    
	private SlotRepository slotRepository;
	@Autowired    
	private DoctorRepository doctorRepository;
	@Autowired    
	private PatientRepository patientRepository;
	@Autowired    
	private UserRepository userRepository;

    /**
     * Pessimistic locking approach.
     *
     * SELECT ... FOR UPDATE locks the slot row for the duration of this
     * transaction. If two requests hit this method for the same slotId
     * concurrently, the second one blocks at the DB level until the first
     * transaction commits or rolls back - then it re-reads the row and
     * sees the updated status.
     *
     * Trade-off: simple to reason about, guarantees correctness, but the
     * lock holds for the whole transaction - under high contention on the
     * same slot this serializes those requests and adds latency.
     */
    @Override
    @Transactional
    public AppointmentResponseDto bookAppointment(Long patientUserId, AppointmentBookRequestDto request) {
        Slot slot = slotRepository.findByIdForUpdate(request.slotId())
            .orElseThrow(() -> new ResourceNotFoundException("Slot not found: " + request.slotId()));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotNotAvailableException("Slot " + request.slotId() + " is no longer available");
        }

        Doctor doctor = slot.getDoctor();
        Patient patient = patientRepository.findByUserId(patientUserId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientUserId));

        slot.setStatus(SlotStatus.BOOKED);

//        Appointment appointment = Appointment.builder()
//            .doctor(doctor)
//            .patient(patient)
//            .slot(slot)
//            .status(AppointmentStatus.BOOKED)
//            .build();
        Appointment appointment = new Appointment(
        		null,
        	    patient,
        	    doctor,
        	    slot,
        	    AppointmentStatus.BOOKED,
        	    ""
        	);

        appointment = appointmentRepository.save(appointment);
        return toResponseDto(appointment);
    }

    @Override
    public AppointmentResponseDto getAppointmentById(Long appointmentId) {
        Appointment appointment = findAppointmentOrThrow(appointmentId);
        return toResponseDto(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponseDto rescheduleAppointment(Long appointmentId, AppointmentRescheduleRequestDto request) {
        Appointment appointment = findAppointmentOrThrow(appointmentId); // patient/admin only

        Slot oldSlot = slotRepository.findByIdForUpdate(appointment.getSlot().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Slot not found: " + appointment.getSlot().getId()));
        Slot newSlot = slotRepository.findByIdForUpdate(request.newSlotId())
            .orElseThrow(() -> new ResourceNotFoundException("Slot not found: " + request.newSlotId()));

        if (newSlot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotNotAvailableException("Slot " + request.newSlotId() + " is no longer available");
        }
        if (!newSlot.getDoctor().getId().equals(oldSlot.getDoctor().getId())) {
            throw new InvalidRequestException("Rescheduling must stay with the same doctor - book a new appointment to switch doctors");
        }

        oldSlot.setStatus(SlotStatus.AVAILABLE);
        newSlot.setStatus(SlotStatus.BOOKED);
        appointment.setSlot(newSlot);

        return toResponseDto(appointment);
    }
    
    @Override
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = findAppointmentOrThrow(appointmentId); // patient, doctor, or admin
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.getSlot().setStatus(SlotStatus.AVAILABLE);
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsForDoctor(Long doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndSlot_SlotDate(doctorId, date).stream()
            .map(this::toResponseDto)
            .toList();
    }

    private Appointment findAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    private AppointmentResponseDto toResponseDto(Appointment a) {
        return new AppointmentResponseDto(a.getId(), a.getDoctor().getId(), a.getDoctor().getFullName(),
            a.getPatient().getId(), a.getPatient().getFullName(),
            a.getSlot().getSlotDate(), a.getSlot().getStartTime(), a.getSlot().getEndTime(), a.getStatus());
    }
}