package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.PartyRequestDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.mappers.PartyMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.services.Interface.PartyServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.PlayStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.example.kmerquiz.repositories.UserPartyRepository;

@Transactional
@Service
@Slf4j
public class PartyService implements PartyServiceInt {

    private final PartyRepository partyRepository;
    private final PartyMapper partyMapper;
    private final UserPartyRepository userPartyRepository;

    public PartyService(PartyRepository partyRepository,
                        PartyMapper partyMapper,
                        UserPartyRepository userPartyRepository) {
        this.partyRepository = partyRepository;
        this.partyMapper = partyMapper;
        this.userPartyRepository = userPartyRepository;
    }

    @Override
    public PartyResponseDTO createParty(PartyRequestDTO requestDTO) {
        Party party = partyMapper.toEntity(requestDTO);
        Party savedParty = partyRepository.save(party);

        log.info("Partie créée avec succès : codeParty={}, maxPlayers={}, status={}",
                savedParty.getCodeParty(),
                savedParty.getMaxPlayersParty(),
                savedParty.getPlayStatus());

        return partyMapper.toResponseDTO(savedParty);
    }

    @Override
    public PartyResponseDTO updateParty(Long codeParty, PartyRequestDTO requestDTO) {
        Party existingParty = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceNotFoundException("Party", "codeParty", codeParty));

        partyMapper.updateEntityFromDTO(requestDTO, existingParty);
        Party updatedParty = partyRepository.save(existingParty);

        log.info("Partie modifiée avec succès : codeParty={}, maxPlayers={}, status={}",
                updatedParty.getCodeParty(),
                updatedParty.getMaxPlayersParty(),
                updatedParty.getPlayStatus());

        return partyMapper.toResponseDTO(updatedParty);
    }

    @Override
    @Transactional(readOnly = true)
    public PartyResponseDTO getPartyById(Long codeParty) {
        Party party = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceNotFoundException("Party", "codeParty", codeParty));
        return partyMapper.toResponseDTO(party);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartyResponseDTO> getAllParties() {
        return partyMapper.toResponseDTOList(partyRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartyResponseDTO> getPartiesByStatus(PlayStatus status) {
        return partyMapper.toResponseDTOList(partyRepository.findByPlayStatus(status));
    }

    @Override
    public PartyResponseDTO updatePartyStatus(Long codeParty, PlayStatus status) {
        Party party = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceNotFoundException("Party", "codeParty", codeParty));
        party.setPlayStatus(status);
        Party updatedParty = partyRepository.save(party);

        log.info("Statut de la partie modifié : codeParty={}, nouveauStatus={}",
                updatedParty.getCodeParty(),
                updatedParty.getPlayStatus());

        return partyMapper.toResponseDTO(updatedParty);
    }

    @Override
    public void deleteParty(Long codeParty) {
        if (!partyRepository.existsById(codeParty)) {
            throw new RessourceNotFoundException("Party", "codeParty", codeParty);
        }

        long participantCount =
                userPartyRepository.countByIdUserParty_idParty(codeParty);

        if (participantCount > 0) {
            log.warn("Suppression de la partie refusée : codeParty={}, nombreParticipants={}",
                    codeParty, participantCount);
            return;
        }

        partyRepository.deleteById(codeParty);

        log.info("Partie supprimée avec succès : codeParty={}", codeParty);
    }
}