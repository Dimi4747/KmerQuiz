package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.RessourceRequestDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.entities.Resources;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RessourceMapper {
    @Mapping(target = "IdQuestion", source = "question.idQuestion")
    @Mapping(target = "IdGain", source = "gain.idGain")
    RessourceResponseDTO toResponseDTO(Resources resources);

    @Mapping(target = "idResource", ignore = true)
    @Mapping(target = "question", ignore = true)
    @Mapping(target = "gain", ignore = true)
    Resources toEntity(RessourceRequestDTO resourceRequestDTO);

    List<Resources> toEntityList(List<RessourceRequestDTO> resources);

    @Mapping(target = "idResource", ignore = true)
    @Mapping(target = "question", ignore = true)
    @Mapping(target = "gain", ignore = true)
    void updateEntityFromDTO(RessourceRequestDTO requestDTO, @MappingTarget Resources existing);

    List<RessourceResponseDTO> toResponseDTOList(List<Resources> all);
}
