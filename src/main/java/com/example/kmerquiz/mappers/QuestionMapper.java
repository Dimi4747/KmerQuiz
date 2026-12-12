package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.QuestionRequestDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.entities.Question;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring",
        uses = {DifficultyMapper.class, ResponseMapper.class, RessourceMapper.class, CategoryMapper.class})
public interface QuestionMapper {
    @Mapping(target = "IdQuestion", source = "idQuestion")
    @Mapping(target = "category", source = "categories")
    @Mapping(target = "ressources", source = "resources")
    QuestionResponseDTO toDTO(Question question);

    @Mapping(target = "idQuestion", ignore = true)
    @Mapping(target = "quizQuestions", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "responses", ignore = true)
    @Mapping(target = "resources", ignore = true)
    Question toEntity(QuestionRequestDTO questionRequestDTO);

    List<QuestionResponseDTO> toDTOList(List<Question> questions);
    List<Question> toEntityList(List<QuestionRequestDTO> questionRequestDTOs);

    @Mapping(target = "idQuestion", ignore = true)
    @Mapping(target = "quizQuestions", ignore = true)
    @Mapping(target = "difficulty", ignore = true)
    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "responses", ignore = true)
    @Mapping(target = "resources", ignore = true)
    void updateEntityFromDTO(QuestionRequestDTO requestDTO, @MappingTarget Question existingQuestion);
}
