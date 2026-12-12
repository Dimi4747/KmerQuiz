package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.QuizQuestionResponseDTO;

import java.util.List;

public interface QuizQuestionServeiceInt {
    QuizQuestionResponseDTO addQuestionToQuiz(Long idQuiz, Long idQuestion, boolean status);
    void removeQuestionFromQuiz(Long idQuiz, Long idQuestion);
    List<QuizQuestionResponseDTO> getQuestionsByQuiz(Long idQuiz);
    List<QuizQuestionResponseDTO> getQuizzesByQuestion(Long idQuestion);
    QuizQuestionResponseDTO updateQuizQuestionStatus(Long idQuiz, Long idQuestion, boolean status);
}
