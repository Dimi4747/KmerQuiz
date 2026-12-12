package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.services.Interface.CategoryServiceInt;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryServiceInt categoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDTO create(@Valid @RequestBody CategoryDTO dto) {
        return categoryService.save(dto);
    }

    @GetMapping
    public List<CategoryDTO> getAll(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            return categoryService.findAll();
        }
        return categoryService.findByLabelCategory(name);
    }

    @GetMapping("/{id}")
    public CategoryDTO getById(@PathVariable long id) {
        return categoryService.getCategoryById(id);
    }

    @GetMapping("/{id}/questions")
    public List<QuestionResponseDTO> getQuestions(@PathVariable long id) {
        return categoryService.findAllQuestions(id);
    }

    @PutMapping("/{id}")
    public CategoryDTO update(@PathVariable long id, @Valid @RequestBody CategoryDTO dto) {
        return categoryService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        categoryService.delete(id);
    }
}