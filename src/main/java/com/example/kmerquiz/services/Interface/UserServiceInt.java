package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;

import java.util.List;

public interface UserServiceInt {
    UserResponseDTO createUser(UserRequestDTO userRequestDTO);
    UserResponseDTO updateUser(UserRequestDTO userRequestDTO);

    UserResponseDTO updateUser(String IdUser, UserRequestDTO userRequestDTO);

    UserResponseDTO findUserById(String IdUser);
    List<UserResponseDTO> findAllUsers();
    List<UserResponseDTO> findAllUsersByUserToken(String token);
    void deleteUserById(String IdUser);
    int calculateUserScore(String IdUser);
    List<UserGainDTO>getGainHistory(String IdUser);
    List<PartyResponseDTO> getAllParty(String IdUser);
}
