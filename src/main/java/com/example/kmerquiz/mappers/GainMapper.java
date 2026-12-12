package com.example.kmerquiz.mappers;


import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.entities.Gain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GainMapper {
    @Mapping(target = "IdGain", source = "idGain")
    GainDTO toDTO(Gain gain);

    @Mapping(target = "idGain", ignore = true)
    @Mapping(target = "resources", ignore = true)
    Gain toEntity(GainDTO gainDTO);

    List<GainDTO> toDTOList(List<Gain> gainList);
    List<Gain> toEntityList(List<GainDTO> gainDTOList);

    @Mapping(target = "idGain", ignore = true)
    @Mapping(target = "resources", ignore = true)
    void updateEntityFromDTO(GainDTO gainDTO, @MappingTarget Gain existingGain);
}
