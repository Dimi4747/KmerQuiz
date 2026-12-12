package com.example.kmerquiz.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank String pseudoUser,
        @NotBlank String passwordUser
) {}