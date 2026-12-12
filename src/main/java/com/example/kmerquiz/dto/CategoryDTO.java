package com.example.kmerquiz.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDTO(
        @Nullable
      Long IdCategory,
      @NotBlank
      @Size(min = 5, max = 100)
      String labelCategory,
      @Nullable
      String description
) {
}
