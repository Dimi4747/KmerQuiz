package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.UserPartyDTO;
import com.example.kmerquiz.entities.UserParty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserPartyMapper {
    @Mapping(target = "IdUser", source = "user.idUser")
    @Mapping(target = "codeParty", source = "party.codeParty")
    @Mapping(target = "score", source = "scorePlayer")
    UserPartyDTO toDTO(UserParty userParty);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "party", ignore = true)
    @Mapping(target = "idUserParty", ignore = true)
    @Mapping(target = "scorePlayer", source = "score")
    UserParty toEntity(UserPartyDTO userPartyDTO);

    List<UserPartyDTO> toDTOList(List<UserParty> userPartyList);
    List<UserParty> toEntityList(List<UserPartyDTO> userPartyDTOList);
}
