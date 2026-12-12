package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.RoleUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record UserRequestDTO(
    @NotBlank
    @Size(min = 8, max =30 )
   String pseudoUser,
   @Email
   String emailUser,
   @Size(min = 9, max = 12)
   String phoneUser,
   String avatarUser,
   @Size(min = 8)
   String passwordUser,
    @NotNull
    RoleUser roleUser

    ){

}
