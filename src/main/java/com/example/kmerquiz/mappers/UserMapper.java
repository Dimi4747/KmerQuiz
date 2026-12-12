package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "idUser", ignore = true)
    @Mapping(target = "inscriptionDateUser", ignore = true)
    @Mapping(target = "roleUser", ignore = true)
    @Mapping(target = "globalScore", ignore = true)
    @Mapping(target = "userStatut", ignore = true)
    @Mapping(target = "quizList", ignore = true)
    User toEntity(UserRequestDTO userRequestDTO);

    @Mapping(target = "IdUser", source = "idUser")
    @Mapping(target = "InscriptionDateUser", source = "inscriptionDateUser")
    UserResponseDTO toDTO(User user);

    List<UserResponseDTO> toDTOList(List<User> users);

    List<User> toEntityList(List<UserRequestDTO> userRequestDTOList);
}