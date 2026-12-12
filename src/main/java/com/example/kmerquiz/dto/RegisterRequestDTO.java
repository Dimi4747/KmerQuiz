package com.example.kmerquiz.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
        @NotBlank String pseudoUser,
        @Nullable @Email String emailUser,
        @NotBlank String phoneUser,
        @Nullable String avatarUser,
        @NotBlank @Size(min = 8) String passwordUser
) {}