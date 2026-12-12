package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.entities.Difficulty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DifficultyMapper {
    @Mapping(target = "IdDifficulty", source = "idDifficulty")
    DifficultyDTO toDTO(Difficulty difficulty);

    @Mapping(target = "idDifficulty", ignore = true)
    @Mapping(target = "questions", ignore = true)
    Difficulty toEntity(DifficultyDTO difficultyDTO);

    List<DifficultyDTO> toDTOList(List<Difficulty> difficultyList);
    List<Difficulty> toEntityList(List<DifficultyDTO> difficultyDTOList);
}
