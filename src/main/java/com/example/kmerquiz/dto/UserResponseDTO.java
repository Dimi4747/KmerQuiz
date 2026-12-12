package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;


import java.util.Date;

public record UserResponseDTO(
        String IdUser,
        String pseudoUser,
        String emailUser,
        String phoneUser,
        String avatarUser,
        Date InscriptionDateUser,
        RoleUser roleUser,
        UserStatut userStatut,
        int globalScore
) {
}
