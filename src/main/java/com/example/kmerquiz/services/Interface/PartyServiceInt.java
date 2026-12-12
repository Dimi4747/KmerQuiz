package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.PartyRequestDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.utils.PlayStatus;

import java.util.List;

public interface PartyServiceInt {
    PartyResponseDTO createParty(PartyRequestDTO requestDTO);
    PartyResponseDTO updateParty(Long codeParty, PartyRequestDTO requestDTO);
    PartyResponseDTO getPartyById(Long codeParty);
    List<PartyResponseDTO> getAllParties();
    List<PartyResponseDTO> getPartiesByStatus(PlayStatus status);
    PartyResponseDTO updatePartyStatus(Long codeParty, PlayStatus status);
    void deleteParty(Long codeParty);
}
