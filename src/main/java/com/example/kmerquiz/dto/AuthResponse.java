package com.example.kmerquiz.dto;

public record AuthResponse(
        String token, String tokenType, UserResponseDTO user
) {
}
