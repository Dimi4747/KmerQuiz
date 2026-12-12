package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.TypeRessources;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RessourceResponseDTO(
        @NotBlank
        String urlRessources,
        @Nullable
        String description,
        @NotBlank
        @Size(max = 10)
        String extensionRessources,
        @NotNull
        TypeRessources typeRessources,
        @Nullable
        Long IdQuestion,
        @Nullable
        Long IdGain
) {
}
