package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;
import com.example.kmerquiz.services.Interface.QuizServiceInt;
import com.example.kmerquiz.utils.TypeGain;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizServiceInt quizService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponseDTO save(@Valid @RequestBody QuizRequestDTO dto) {
        return quizService.save(dto);
    }

    @GetMapping
    public List<QuizResponseDTO> findAll() {
        return quizService.findAll();
    }

    @GetMapping("/{id}")
    public QuizResponseDTO findById(@PathVariable long id) {
        return quizService.findById(id);
    }

    @GetMapping("/end-date")
    public List<QuizResponseDTO> findByEndDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date date) {
        return quizService.findAllByEndDate(date);
    }

    @GetMapping("/gain-type")
    public List<QuizResponseDTO> findByGainType(@RequestParam TypeGain type) {
        return quizService.findAllByTyGain(type.name());
    }

    @GetMapping("/top")
    public List<QuizResponseDTO> findTop(@RequestParam(defaultValue = "5") int n) {
        return quizService.findByTopQuiz(n);
    }

    @PutMapping("/{id}")
    public QuizResponseDTO update(@PathVariable long id, @Valid @RequestBody QuizRequestDTO dto) {
        return quizService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable long id) {
        quizService.deleteById(id);
    }
}