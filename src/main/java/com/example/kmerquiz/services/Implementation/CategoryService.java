package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.mappers.CategoryMapper;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.repositories.CategoryRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.services.Interface.CategoryServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryServiceInt {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final QuestionRepository questionRepository;
    private final QuestionMapper questionMapper;


    @Override
    public CategoryDTO save(CategoryDTO categoryDTO) {
        if(categoryRepository.existsByLabelCategoryIgnoreCase(categoryDTO.labelCategory())){
            throw new DuplicatedRessourceException("Category already exists");
        }
        Category category = categoryMapper.toEntity(categoryDTO);
        Category result = categoryRepository.save(category);
        return categoryMapper.toDTO(result);
    }

    @Override
    public CategoryDTO update(long IdCategory, CategoryDTO categoryDTO) {
        Category category = categoryRepository.findById(IdCategory)
                .orElseThrow(() -> new RessourceNotFoundException("Category not found"));
        if (categoryRepository.existsByLabelCategoryIgnoreCaseAndIdCategoryNot(
                categoryDTO.labelCategory(), IdCategory)) {
            throw new DuplicatedRessourceException("Category already exists");
        }
        category.setLabelCategory(categoryDTO.labelCategory());
        category.setDescription(categoryDTO.description());
        return categoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public List<CategoryDTO> findAll() {
        return categoryMapper.toDTOList(categoryRepository.findAll());
    }

    @Override
    public List<CategoryDTO> findByLabelCategory(String categoryName) {
        return categoryMapper.toDTOList(categoryRepository.findAllByLabelCategoryContainingIgnoreCase(categoryName));
    }

    @Override
    public CategoryDTO getCategoryById(long IdCategory) {
        return categoryRepository.findById(IdCategory)
                .map(categoryMapper::toDTO)
                .orElseThrow(() -> new RessourceNotFoundException("Category not found"));
    }

    @Override
    public void delete(long IdCategory) {
        if (!categoryRepository.existsById(IdCategory)) {
            throw new RessourceNotFoundException("Category not found");
        }
        categoryRepository.deleteById(IdCategory);
    }

    @Override
    public List<QuestionResponseDTO> findAllQuestions(long IdCategory) {
        return questionMapper.toDTOList(questionRepository.findAllByCategories_IdCategory(IdCategory));
    }
}
