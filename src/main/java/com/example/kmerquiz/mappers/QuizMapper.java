package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;
import com.example.kmerquiz.entities.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface QuizMapper {
    @Mapping(target = "IdQuiz", source = "idQuiz")
    @Mapping(target = "idUser", source = "user.idUser")
    @Mapping(target = "codeParty", source = "parties.codeParty")
    QuizResponseDTO toDTO(Quiz quiz);

    @Mapping(target = "idQuiz", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "quizQuestions", ignore = true)
    @Mapping(target = "parties", ignore = true)
    Quiz toEntity(QuizRequestDTO quizRequestDTO);

    List<QuizResponseDTO> toDTOList(List<Quiz> quizzes);
    List<Quiz> toEntityList(List<QuizRequestDTO> QuizRequestDTOs);
}
