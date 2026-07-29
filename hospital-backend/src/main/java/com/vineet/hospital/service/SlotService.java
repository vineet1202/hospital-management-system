package com.vineet.hospital.service;

import java.util.List;

import com.vineet.hospital.dto.request.SlotCreateRequestDto;
import com.vineet.hospital.dto.request.SlotGenerateRequestDto;
import com.vineet.hospital.dto.response.SlotResponseDto;

public interface SlotService {
    SlotResponseDto createSlot(Long doctorId, SlotCreateRequestDto request);
    List<SlotResponseDto> generateSlots(Long doctorId, SlotGenerateRequestDto request);
    void deleteSlot(Long doctorId, Long slotId);
}
