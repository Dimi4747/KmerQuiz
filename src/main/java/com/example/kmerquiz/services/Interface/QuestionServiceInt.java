package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.QuestionRequestDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;

import java.util.List;

public interface QuestionServiceInt {
    QuestionResponseDTO createQuestion(QuestionRequestDTO requestDTO);
    QuestionResponseDTO updateQuestion(Long idQuestion, QuestionRequestDTO requestDTO);
    QuestionResponseDTO getQuestionById(Long idQuestion);
    List<QuestionResponseDTO> getAllQuestions();
    List<QuestionResponseDTO> getQuestionsByDifficulty(Long idDifficulty);
    List<QuestionResponseDTO> getQuestionsByCategory(Long idCategory);
    void deleteQuestion(Long idQuestion);
}
