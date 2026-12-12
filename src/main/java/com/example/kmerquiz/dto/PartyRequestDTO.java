package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.PlayStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PartyRequestDTO(
       @PositiveOrZero
       @Min(value = 1)
        int maxPlayersParty,
       @NotNull
       PlayStatus playStatus
) {
}
