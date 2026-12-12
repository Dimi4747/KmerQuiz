package com.example.kmerquiz.dto;

public record QuizQuestionResponseDTO(
        Long idQuestion,
        Long idQuiz,
        boolean status
) {
}
