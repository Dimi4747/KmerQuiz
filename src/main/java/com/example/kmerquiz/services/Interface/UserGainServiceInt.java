package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.UserGainDTO;

import java.util.List;

public interface UserGainServiceInt {
    UserGainDTO awardGainToUser(String idUser, Long idGain);
    List<UserGainDTO> getGainsByUser(String idUser);
    List<UserGainDTO> getUsersByGain(Long idGain);
    void revokeGainFromUser(String idUser, Long idGain);
}
