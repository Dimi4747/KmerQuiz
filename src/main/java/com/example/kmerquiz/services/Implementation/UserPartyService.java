package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.UserPartyDTO;
import com.example.kmerquiz.entities.IdUserParty;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.entities.UserParty;
import com.example.kmerquiz.mappers.UserPartyMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.Interface.UserPartyServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserPartyService implements UserPartyServiceInt {

    private final UserPartyRepository userPartyRepository;
    private final UserRepository userRepository;
    private final PartyRepository partyRepository;
    private final UserPartyMapper userPartyMapper;

    public UserPartyService(
            UserPartyRepository userPartyRepository,
            UserRepository userRepository,
            PartyRepository partyRepository,
            UserPartyMapper userPartyMapper
    ) {
        this.userPartyRepository = userPartyRepository;
        this.userRepository = userRepository;
        this.partyRepository = partyRepository;
        this.userPartyMapper = userPartyMapper;
    }

    @Override
    public UserPartyDTO joinParty(String idUser, Long codeParty) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceNotFoundException("User", "idUser", idUser));

        Party party = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceNotFoundException("Party", "codeParty", codeParty));

        IdUserParty id = new IdUserParty(idUser, codeParty);
        if (userPartyRepository.existsById(id)) {
            throw new DuplicatedRessourceException("User already joined party: " + codeParty);
        }

        List<UserParty> currentParticipants = userPartyRepository.findByIdUserParty_idParty(codeParty);
        if (currentParticipants.size() >= party.getMaxPlayersParty()) {
            throw new DuplicatedRessourceException(
                    "Party is already full (max: " + party.getMaxPlayersParty() + ")");
        }

        UserParty userParty = new UserParty();
        userParty.setIdUserParty(id);
        userParty.setUser(user);
        userParty.setParty(party);
        userParty.setScorePlayer(0.0);

        UserParty saved = userPartyRepository.save(userParty);
        return userPartyMapper.toDTO(saved);
    }

    @Override
    public UserPartyDTO updateScore(String idUser, Long codeParty, double score) {
        IdUserParty id = new IdUserParty(idUser, codeParty);
        UserParty userParty = userPartyRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException(
                        "UserParty not found for user " + idUser + " and party " + codeParty));

        userParty.setScorePlayer(score);
        UserParty updated = userPartyRepository.save(userParty);
        return userPartyMapper.toDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserPartyDTO> getPartyParticipants(Long codeParty) {
        if (!partyRepository.existsById(codeParty)) {
            throw new RessourceNotFoundException("Party", "codeParty", codeParty);
        }
        return userPartyMapper.toDTOList(userPartyRepository.findByIdUserParty_idParty(codeParty));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserPartyDTO> getPartyLeaderboard(Long codeParty) {
        if (!partyRepository.existsById(codeParty)) {
            throw new RessourceNotFoundException("Party", "codeParty", codeParty);
        }
        return userPartyMapper.toDTOList(
                userPartyRepository.findByIdUserParty_idPartyOrderByScorePlayerDesc(codeParty));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserPartyDTO> getUserParties(String idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RessourceNotFoundException("User", "idUser", idUser);
        }
        return userPartyMapper.toDTOList(userPartyRepository.findByIdUserParty_idUser(idUser));
    }

    @Override
    public void leaveParty(String idUser, Long codeParty) {
        IdUserParty id = new IdUserParty(idUser, codeParty);
        if (!userPartyRepository.existsById(id)) {
            throw new RessourceNotFoundException(
                    "UserParty not found for user " + idUser + " and party " + codeParty);
        }
        userPartyRepository.deleteById(id);
    }
}