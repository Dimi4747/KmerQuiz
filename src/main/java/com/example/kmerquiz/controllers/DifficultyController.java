package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.services.Interface.DifficultyServiceInt;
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
@RequestMapping("/api/difficulties")
@RequiredArgsConstructor
public class DifficultyController {

    private final DifficultyServiceInt difficultyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DifficultyDTO save(@Valid @RequestBody DifficultyDTO dto) {
        return difficultyService.save(dto);
    }

    @GetMapping("/{id}")
    public DifficultyDTO getById(@PathVariable long id) {
        return difficultyService.getDifficultyById(id);
    }

    @GetMapping("/search")
    public List<DifficultyDTO> searchByLabel(@RequestParam String label) {
        return difficultyService.getByLabelDifficulty(label);
    }

    @GetMapping("/{id}/questions")
    public List<QuestionResponseDTO> getQuestions(@PathVariable long id) {
        return difficultyService.findAllQuestions(id);
    }

    @PutMapping
    public DifficultyDTO update(@Valid @RequestBody DifficultyDTO dto) {
        return difficultyService.update(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable long id) {
        difficultyService.deleteById(id);
    }

    @DeleteMapping("/label/{label}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByLabel(@PathVariable String label) {
        difficultyService.deleteByLabelDifficulty(label);
    }
}