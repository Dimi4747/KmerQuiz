package com.example.kmerquiz.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record UserGainDTO(
        @NotNull
        String IdUser,
        @NotNull
        Long IdGain,
        @Nullable
        Date gettingDate
) {
}
