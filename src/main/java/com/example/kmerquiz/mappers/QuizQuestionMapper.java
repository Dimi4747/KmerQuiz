package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.QuizQuestionRequestDTO;
import com.example.kmerquiz.dto.QuizQuestionResponseDTO;
import com.example.kmerquiz.entities.QuizQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface QuizQuestionMapper {
    @Mapping(target = "idQuestion", source = "question.idQuestion")
    @Mapping(target = "idQuiz", source = "quiz.idQuiz")
    QuizQuestionResponseDTO toDTO(QuizQuestion quizquestion);

    @Mapping(target = "idQuizQuestion", ignore = true)
    @Mapping(target = "question", ignore = true)
    @Mapping(target = "quiz", ignore = true)
    QuizQuestion toEntity(QuizQuestionRequestDTO quizQuestionRequestDTO);

    List<QuizQuestionResponseDTO> toDTOList(List<QuizQuestion> quizQuestions);
    List<QuizQuestion> toEntityList(List<QuizQuestionRequestDTO> quizQuestionRequestDTOs);
}
