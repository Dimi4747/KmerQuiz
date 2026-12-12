package com.example.kmerquiz.dto;

import jakarta.validation.constraints.NotNull;


public record QuizQuestionRequestDTO(
        @NotNull
        Long idQuestion,
        @NotNull
        Long idQuiz,
        @NotNull
        Boolean status
) {
}