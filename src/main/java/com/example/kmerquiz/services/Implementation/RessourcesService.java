package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.RessourceRequestDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Resources;
import com.example.kmerquiz.mappers.RessourceMapper;
import com.example.kmerquiz.repositories.GainRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.RessourceRepository;
import com.example.kmerquiz.services.Interface.RessourceServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.TypeRessources;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Transactional
@Service
public class RessourcesService  implements RessourceServiceInt {
    private final RessourceRepository ressourceRepository;
    private final QuestionRepository questionRepository;
    private final GainRepository gainRepository;
    private final RessourceMapper ressourceMapper;

    public RessourcesService(
            RessourceRepository ressourceRepository,
            QuestionRepository questionRepository,
            GainRepository gainRepository,
            RessourceMapper ressourceMapper) {
        this.ressourceRepository = ressourceRepository;
        this.questionRepository = questionRepository;
        this.gainRepository = gainRepository;
        this.ressourceMapper = ressourceMapper;
    }


    @Override
    public RessourceResponseDTO createRessource(RessourceRequestDTO requestDTO) {
        Question question = null;
        if (requestDTO.IdQuestion() != null) {
            question = questionRepository.findById(requestDTO.IdQuestion())
                    .orElseThrow(() -> new RessourceNotFoundException("Question", "idQuestion", requestDTO.IdQuestion()));
        }

        Gain gain = null;
        if (requestDTO.IdGain() != null) {
            gain = gainRepository.findById(requestDTO.IdGain())
                    .orElseThrow(() -> new RessourceNotFoundException("Gain", "idGain", requestDTO.IdGain()));
        }

        Resources ressource = ressourceMapper.toEntity(requestDTO);
        ressource.setQuestion(question);
        ressource.setGain(gain);

        Resources saved = ressourceRepository.save(ressource);
        return ressourceMapper.toResponseDTO(saved);
    }

    @Override
    public RessourceResponseDTO updateRessource(Long idRessources, RessourceRequestDTO requestDTO) {
        Resources existing = ressourceRepository.findById(idRessources)
                .orElseThrow(() -> new RessourceNotFoundException("Ressource", "idRessources", idRessources));

        Question question = null;
        if (requestDTO.IdQuestion() != null) {
            question = questionRepository.findById(requestDTO.IdQuestion())
                    .orElseThrow(() -> new RessourceNotFoundException("Question", "idQuestion", requestDTO.IdQuestion()));
        }

        Gain gain = null;
        if (requestDTO.IdGain() != null) {
            gain = gainRepository.findById(requestDTO.IdGain())
                    .orElseThrow(() -> new RessourceNotFoundException("Gain", "idGain", requestDTO.IdGain()));
        }

        ressourceMapper.updateEntityFromDTO(requestDTO, existing);
        existing.setQuestion(question);
        existing.setGain(gain);

        Resources updated = ressourceRepository.save(existing);
        return ressourceMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public RessourceResponseDTO getRessourceById(Long idRessources) {
        Resources ressource = ressourceRepository.findById(idRessources)
                .orElseThrow(() -> new RessourceNotFoundException("Ressource", "idRessources", idRessources));
        return ressourceMapper.toResponseDTO(ressource);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> getAllRessources() {
        return ressourceMapper.toResponseDTOList(ressourceRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> getRessourcesByType(TypeRessources typeRessource) {
        return ressourceMapper.toResponseDTOList(ressourceRepository.findByTypeRessources(typeRessource));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> getRessourcesByQuestion(Long idQuestion) {
        return ressourceMapper.toResponseDTOList(ressourceRepository.findByQuestion_IdQuestion(idQuestion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> getRessourcesByGain(Long idGain) {
        return ressourceMapper.toResponseDTOList(ressourceRepository.findByGain_IdGain(idGain));
    }

    @Override
    public void deleteRessource(Long idRessources) {
        if (!ressourceRepository.existsById(idRessources)) {
            throw new RessourceNotFoundException("Ressource", "idRessources", idRessources);
        }
        ressourceRepository.deleteById(idRessources);
    }
}
