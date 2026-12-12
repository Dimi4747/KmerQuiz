package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.PartyRequestDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.entities.Party;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PartyMapper {
    @Mapping(target = "CodeParty", source = "codeParty")
    PartyResponseDTO toResponseDTO(Party party);

    @Mapping(target = "codeParty", ignore = true)
    @Mapping(target = "createdParty", ignore = true)
    @Mapping(target = "quizzes", ignore = true)
    Party toEntity(PartyRequestDTO partyRequestDTO);

    List<PartyResponseDTO> toDTOList(List<Party> parties);
    List<Party> toEntityList(List<PartyRequestDTO> partyRequestDTOs);

    @Mapping(target = "codeParty", ignore = true)
    @Mapping(target = "createdParty", ignore = true)
    @Mapping(target = "quizzes", ignore = true)
    void updateEntityFromDTO(PartyRequestDTO requestDTO, @MappingTarget Party existingParty);

    List<PartyResponseDTO> toResponseDTOList(List<Party> all);
}
