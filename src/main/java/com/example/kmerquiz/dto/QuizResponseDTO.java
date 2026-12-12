package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.PlayStatus;

import java.util.Date;

public record QuizResponseDTO(
        Long IdQuiz,
        String titleQuiz,
        String descriptionQuiz,
        int durationQuiz,
        int nbrQuestion,
        double totalScore,
        double scoreMinQuiz,
        Date beginDateQuiz,
        Date endDateQuiz,
        String idUser,
        Boolean isValidatedquiz,
        PlayStatus statusQuiz,
        UserResponseDTO user,
        String codeParty
) {
}
