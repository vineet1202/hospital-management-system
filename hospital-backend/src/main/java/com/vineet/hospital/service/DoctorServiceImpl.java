package com.vineet.hospital.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vineet.hospital.dto.request.DoctorUpdateRequestDto;
import com.vineet.hospital.dto.response.DoctorResponseDto;
import com.vineet.hospital.dto.response.SlotResponseDto;
import com.vineet.hospital.exception.ResourceNotFoundException;
import com.vineet.hospital.model.Doctor;
import com.vineet.hospital.model.Slot;
import com.vineet.hospital.model.SlotStatus;
import com.vineet.hospital.repository.DoctorRepository;
import com.vineet.hospital.repository.SlotRepository;

import jakarta.transaction.Transactional;

@Service
public class DoctorServiceImpl implements DoctorService {

	@Autowired
    private DoctorRepository doctorRepository;	
	
	@Autowired
    private SlotRepository slotRepository;

    @Override
    public List<DoctorResponseDto> getAllDoctors(String specialization) {
        List<Doctor> doctors = (specialization == null || specialization.isBlank())
            ? doctorRepository.findAll()
            : doctorRepository.findBySpecializationIgnoreCase(specialization);
        return doctors.stream().map(this::toResponseDto).toList();
    }

    @Override
    public DoctorResponseDto getDoctorById(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
        return toResponseDto(doctor);
    }

    @Override
    public List<SlotResponseDto> getAvailableSlots(Long doctorId, LocalDate date) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found: " + doctorId);
        }
        return slotRepository.findByDoctorIdAndSlotDateAndStatus(doctorId, date, SlotStatus.AVAILABLE)
            .stream()
            .map(this::toSlotDto)
            .toList();
    }

    @Override
    @Transactional
    public DoctorResponseDto updateDoctor(Long doctorId, DoctorUpdateRequestDto request) {
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));

        if (request.qualification() != null) doctor.setQualification(request.qualification());
        if (request.experienceYears() != null) doctor.setExperienceYears(request.experienceYears());
        if (request.consultationFee() != null) doctor.setConsultationFee(request.consultationFee());

        return toResponseDto(doctor); 
    }

    @Override
    @Transactional
    public void deleteDoctor(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found: " + doctorId);
        }
        doctorRepository.deleteById(doctorId);
    }

    private DoctorResponseDto toResponseDto(Doctor d) {
        return new DoctorResponseDto(d.getId(), d.getFullName(), d.getSpecialization(),
            d.getQualification(), d.getExperienceYears(), d.getConsultationFee());
    }

    private SlotResponseDto toSlotDto(Slot s) {
        return new SlotResponseDto(s.getId(), s.getSlotDate(), s.getStartTime(), s.getEndTime(), s.getStatus());
    }
}
