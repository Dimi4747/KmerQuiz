package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.PlayStatus;

import java.util.Date;

public record PartyResponseDTO(
        String CodeParty,
        Date createdParty,
        int maxPlayersParty,
        PlayStatus playStatus
) {
}
