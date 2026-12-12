package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;

import java.util.Date;
import java.util.List;

public interface QuizServiceInt {
    QuizResponseDTO save(QuizRequestDTO quizRequestDTO);
    QuizResponseDTO update(long IdQuiz, QuizRequestDTO quizRequestDTO);
    List<QuizResponseDTO> findAll();
    QuizResponseDTO findById(long IdQuiz);
    void deleteById(long IdQuiz);
    List<QuizResponseDTO> findAllByEndDate(Date endDate);
    List<QuizResponseDTO> findAllByTyGain(String TypeGain);
    List<QuizResponseDTO> findByTopQuiz(int n);

}
