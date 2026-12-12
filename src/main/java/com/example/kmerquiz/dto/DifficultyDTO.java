package com.example.kmerquiz.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DifficultyDTO(@Nullable
      Long IdDifficulty,
      @NotBlank
      @Size(min = 6)
      String labelDifficulty
) {
}
