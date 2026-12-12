package com.example.kmerquiz.dto;


import java.util.List;

public record QuestionResponseDTO(
        Long IdQuestion,
        String questionText1,
        String questionText2,
        String questionText3,
        int durationQuestion,
        DifficultyDTO difficulty,
        List<CategoryDTO> category,
        List<ResponseResponseDTO> responses,
        List<RessourceResponseDTO> ressources
) {
}
