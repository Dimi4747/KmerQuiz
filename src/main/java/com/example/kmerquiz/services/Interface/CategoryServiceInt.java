package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;

import java.util.List;

public interface CategoryServiceInt {
    CategoryDTO save(CategoryDTO categoryDTO);
    CategoryDTO update(long IdCategory, CategoryDTO categoryDTO);
    List<CategoryDTO> findAll();
    List<CategoryDTO> findByLabelCategory(String categoryName);
    CategoryDTO getCategoryById(long IdCategory);
    void delete(long IdCategory);
    List<QuestionResponseDTO>findAllQuestions(long IdCategory);






}
