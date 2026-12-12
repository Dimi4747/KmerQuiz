package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.QuestionRequestDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.services.Interface.QuestionServiceInt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionServiceInt questionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponseDTO create(@Valid @RequestBody QuestionRequestDTO dto) {
        return questionService.createQuestion(dto);
    }

    @GetMapping
    public List<QuestionResponseDTO> getAll(@RequestParam(required = false) Long difficultyId,
                                            @RequestParam(required = false) Long categoryId) {
        if (difficultyId != null) {
            return questionService.getQuestionsByDifficulty(difficultyId);
        }
        if (categoryId != null) {
            return questionService.getQuestionsByCategory(categoryId);
        }
        return questionService.getAllQuestions();
    }

    @GetMapping("/{id}")
    public QuestionResponseDTO getById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }

    @PutMapping("/{id}")
    public QuestionResponseDTO update(@PathVariable Long id,
                                      @Valid @RequestBody QuestionRequestDTO dto) {
        return questionService.updateQuestion(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
    }
}