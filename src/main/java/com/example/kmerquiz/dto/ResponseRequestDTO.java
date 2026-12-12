package com.example.kmerquiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResponseRequestDTO(
         @NotBlank
         String labelResponse,
         @NotNull
         boolean isCorrect
) {
}
