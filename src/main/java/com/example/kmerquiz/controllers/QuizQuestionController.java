package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.QuizQuestionRequestDTO;
import com.example.kmerquiz.dto.QuizQuestionResponseDTO;
import com.example.kmerquiz.services.Interface.QuizQuestionServeiceInt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/quiz-questions")
@RequiredArgsConstructor
public class QuizQuestionController {

    private final QuizQuestionServeiceInt quizQuestionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizQuestionResponseDTO addQuestionToQuiz(@Valid @RequestBody QuizQuestionRequestDTO dto) {
        return quizQuestionService.addQuestionToQuiz(dto.idQuiz(), dto.idQuestion(), dto.status());
    }

    @GetMapping("/quiz/{idQuiz}")
    public List<QuizQuestionResponseDTO> getQuestionsByQuiz(@PathVariable Long idQuiz) {
        return quizQuestionService.getQuestionsByQuiz(idQuiz);
    }

    @GetMapping("/question/{idQuestion}")
    public List<QuizQuestionResponseDTO> getQuizzesByQuestion(@PathVariable Long idQuestion) {
        return quizQuestionService.getQuizzesByQuestion(idQuestion);
    }

    @PatchMapping("/{idQuiz}/{idQuestion}/status")
    public QuizQuestionResponseDTO updateStatus(@PathVariable Long idQuiz,
                                                @PathVariable Long idQuestion,
                                                @RequestParam boolean status) {
        return quizQuestionService.updateQuizQuestionStatus(idQuiz, idQuestion, status);
    }

    @DeleteMapping("/{idQuiz}/{idQuestion}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeQuestionFromQuiz(@PathVariable Long idQuiz, @PathVariable Long idQuestion) {
        quizQuestionService.removeQuestionFromQuiz(idQuiz, idQuestion);
    }
}