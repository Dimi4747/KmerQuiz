package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.mappers.GainMapper;
import com.example.kmerquiz.repositories.GainRepository;
import com.example.kmerquiz.services.Interface.GainServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.TypeGain;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class GainService implements GainServiceInt {
    private final GainRepository gainRepository;
    private final GainMapper gainMapper;

    public GainService(GainRepository gainRepository, GainMapper gainMapper) {
        this.gainRepository = gainRepository;
        this.gainMapper = gainMapper;
    }

    @Override
    public GainDTO createGain(GainDTO gainDTO) {
        Gain gain = gainMapper.toEntity(gainDTO);
        Gain savedGain = gainRepository.save(gain);
        return gainMapper.toDTO(savedGain);
    }

    @Override
    public GainDTO updateGain(Long idGain, GainDTO gainDTO) {
        Gain existingGain = gainRepository.findById(idGain)
                .orElseThrow(() -> new RessourceNotFoundException("Gain", "idGain", idGain));
        gainMapper.updateEntityFromDTO(gainDTO, existingGain);
        Gain updatedGain = gainRepository.save(existingGain);
        return gainMapper.toDTO(updatedGain);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public GainDTO getGainById(Long idGain) {
        Gain gain = gainRepository.findById(idGain)
                .orElseThrow(() -> new RessourceNotFoundException("Gain", "idGain", idGain));
        return gainMapper.toDTO(gain);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<GainDTO> getAllGains() {
        return gainMapper.toDTOList(gainRepository.findAll());
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<GainDTO> getGainsByType(TypeGain typeGain) {
        return gainMapper.toDTOList(gainRepository.findByTypeGain(typeGain));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<GainDTO> getGainsEligibleForScore(double score) {
        return gainMapper.toDTOList(gainRepository.findByScoreMinLessThanEqual(score));
    }

    @Override
    public void deleteGain(Long idGain) {
        if (!gainRepository.existsById(idGain)) {
            throw new RessourceNotFoundException("Gain", "idGain", idGain);
        }
        gainRepository.deleteById(idGain);
    }
}
