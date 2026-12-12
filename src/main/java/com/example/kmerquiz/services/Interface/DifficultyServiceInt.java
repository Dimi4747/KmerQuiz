package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface DifficultyServiceInt {
    DifficultyDTO save(DifficultyDTO difficultyDTO);
    DifficultyDTO getDifficultyById(long IdDifficulty);
    DifficultyDTO update(DifficultyDTO difficultyDTO);
    List<DifficultyDTO> getByLabelDifficulty(String labelDifficulty);
    void deleteByLabelDifficulty(String labelDifficulty);
    void deleteById(long IdDifficulty);
    List<QuestionResponseDTO> findAllQuestions(long IdDifficulty);

    DifficultyDTO create(@Valid DifficultyDTO dto);

    List<DifficultyDTO> getAll();

    DifficultyDTO getById(Long id);

    DifficultyDTO update(Long id, @Valid DifficultyDTO dto);
}
