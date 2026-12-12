package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.TypeGain;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record GainDTO(
        @Nullable
       Long IdGain,
       @PositiveOrZero
       double scoreMin,
       @NotNull
       TypeGain typeGain,
        @NotNull
        String labelGain
) {
}
