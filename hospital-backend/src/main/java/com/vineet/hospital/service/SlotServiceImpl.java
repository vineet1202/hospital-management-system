package com.vineet.hospital.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.vineet.hospital.dto.request.SlotCreateRequestDto;
import com.vineet.hospital.dto.request.SlotGenerateRequestDto;
import com.vineet.hospital.dto.response.SlotResponseDto;
import com.vineet.hospital.exception.DuplicateResourceException;
import com.vineet.hospital.exception.InvalidRequestException;
import com.vineet.hospital.exception.ResourceNotFoundException;
import com.vineet.hospital.model.Doctor;
import com.vineet.hospital.model.Role;
import com.vineet.hospital.model.Slot;
import com.vineet.hospital.model.SlotStatus;
import com.vineet.hospital.model.User;
import com.vineet.hospital.repository.DoctorRepository;
import com.vineet.hospital.repository.SlotRepository;
import com.vineet.hospital.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class SlotServiceImpl implements SlotService {

	@Autowired
    private SlotRepository slotRepository;
	@Autowired
    private DoctorRepository doctorRepository;
	
    @Override
    @Transactional
    public SlotResponseDto createSlot(Long doctorId, SlotCreateRequestDto request) {
    	Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));

        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }
        if (slotRepository.existsByDoctorIdAndSlotDateAndStartTime(doctorId, request.slotDate(), request.startTime())) {
            throw new IllegalStateException("A slot already exists at this date and time");
        }

        Slot slot = new Slot(
        		null,
        		doctor,
        		request.slotDate(),
        		request.startTime(),
        		request.endTime(),
        		SlotStatus.AVAILABLE,
        		null
        	);

        return toDto(slotRepository.save(slot));
    }

    @Override
    @Transactional
    public List<SlotResponseDto> generateSlots(Long doctorId, SlotGenerateRequestDto request) {
    	Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));

        if (!request.dayEndTime().isAfter(request.dayStartTime())) {
        	throw new InvalidRequestException("endTime must be after startTime");
        }

        List<Slot> generated = new ArrayList<>();
        LocalTime cursor = request.dayStartTime();

        while (cursor.plusMinutes(request.slotDurationMinutes()).compareTo(request.dayEndTime()) <= 0) {
            LocalTime slotEnd = cursor.plusMinutes(request.slotDurationMinutes());

            boolean exists = slotRepository.existsByDoctorIdAndSlotDateAndStartTime(doctorId, request.slotDate(), cursor);
            if(exists) {
            	throw new DuplicateResourceException("A slot already exists at this date and time");
            }
            if (!exists) {
                generated.add(
                		new Slot(
                        		null,
                        		doctor,
                        		request.slotDate(),
                        		cursor,
                        		slotEnd,
                        		SlotStatus.AVAILABLE,
                        		null
                        	));
            }
            cursor = slotEnd;
        }

        return slotRepository.saveAll(generated).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public void deleteSlot(Long doctorId, Long slotId) {
    	if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found: " + doctorId);
        }

        Slot slot = slotRepository.findByIdForUpdate(slotId)
            .orElseThrow(() -> new ResourceNotFoundException("Slot not found: " + slotId));

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new InvalidRequestException("Cannot delete a booked slot");
        }

        slotRepository.delete(slot);
    }

    private SlotResponseDto toDto(Slot s) {
        return new SlotResponseDto(s.getId(), s.getSlotDate(), s.getStartTime(), s.getEndTime(), s.getStatus());
    }
}
