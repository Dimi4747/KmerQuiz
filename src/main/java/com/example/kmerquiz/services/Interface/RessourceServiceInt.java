package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.RessourceRequestDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.utils.TypeRessources;

import java.util.List;

public interface RessourceServiceInt {
    RessourceResponseDTO createRessource(RessourceRequestDTO requestDTO);
    RessourceResponseDTO updateRessource(Long idRessources, RessourceRequestDTO requestDTO);
    RessourceResponseDTO getRessourceById(Long idRessources);
    List<RessourceResponseDTO> getAllRessources();
    List<RessourceResponseDTO> getRessourcesByType(TypeRessources typeRessource);
    List<RessourceResponseDTO> getRessourcesByQuestion(Long idQuestion);
    List<RessourceResponseDTO> getRessourcesByGain(Long idGain);
    void deleteRessource(Long idRessources);
}
