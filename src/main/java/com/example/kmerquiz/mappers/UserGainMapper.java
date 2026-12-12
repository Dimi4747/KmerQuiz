package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.entities.UserGain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserGainMapper {
    @Mapping(target = "IdUser", source = "user.idUser")
    @Mapping(target = "IdGain", source = "gain.idGain")
    UserGainDTO toDTO(UserGain userGain);

    @Mapping(target = "idUserGain", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "gain", ignore = true)
    UserGain toEntity(UserGainDTO userGainDTO);

    List<UserGainDTO> toDTOList(List<UserGain> userGainList);
    List<UserGain> toEntityList(List<UserGainDTO> userGainDTOList);
}
