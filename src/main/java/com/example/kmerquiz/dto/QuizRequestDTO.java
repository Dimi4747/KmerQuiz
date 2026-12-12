package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.PlayStatus;
import jakarta.annotation.Nullable;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.Date;
import java.util.List;

public record QuizRequestDTO(
          @NotBlank
          @Size(min = 5, max = 150)
          String titleQuiz,
          @Nullable
          String descriptionQuiz,
          @Positive
          int durationQuiz,
          @Positive
          int nbrQuestion,
          @Positive
          double totalScore,
          @PositiveOrZero
          double scoreMinQuiz,
          @FutureOrPresent
          Date beginDateQuiz,
          @Nullable
          Date endDateQuiz,
          @NotBlank
          String idUser,
          List<Long> IdQuestion,
          @NotNull
          PlayStatus statusQuiz,
          Long codeParty,
          Boolean isValidatedquiz
) {
}
