package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.mappers.CategoryMapper;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.repositories.CategoryRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionMapper questionMapper;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void save_shouldMapSaveAndReturnCategory() {
        CategoryDTO request = new CategoryDTO(null, "History", "World history");
        Category entity = new Category();
        Category saved = new Category();
        CategoryDTO expected = new CategoryDTO(1L, "History", "World history");
        when(categoryRepository.existsByLabelCategoryIgnoreCase("History")).thenReturn(false);
        when(categoryMapper.toEntity(request)).thenReturn(entity);
        when(categoryRepository.save(entity)).thenReturn(saved);
        when(categoryMapper.toDTO(saved)).thenReturn(expected);

        assertThat(categoryService.save(request)).isEqualTo(expected);

        verify(categoryRepository).save(entity);
        verify(categoryMapper).toDTO(saved);
    }

    @Test
    void save_shouldRejectDuplicateLabelWithoutMappingOrSaving() {
        CategoryDTO request = new CategoryDTO(null, "History", "World history");
        when(categoryRepository.existsByLabelCategoryIgnoreCase("History")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.save(request))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Category already exists");

        verifyNoInteractions(categoryMapper);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void update_shouldChangeLabelAndDescriptionAndSave() {
        Category entity = new Category();
        entity.setIdCategory(2L);
        entity.setLabelCategory("Old label");
        entity.setDescription("Old description");
        CategoryDTO request = new CategoryDTO(null, "History", "World history");
        CategoryDTO expected = new CategoryDTO(2L, "History", "World history");
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(entity));
        when(categoryRepository.existsByLabelCategoryIgnoreCaseAndIdCategoryNot("History", 2L))
                .thenReturn(false);
        when(categoryRepository.save(entity)).thenReturn(entity);
        when(categoryMapper.toDTO(entity)).thenReturn(expected);

        assertThat(categoryService.update(2L, request)).isEqualTo(expected);
        assertThat(entity.getLabelCategory()).isEqualTo("History");
        assertThat(entity.getDescription()).isEqualTo("World history");
        verify(categoryRepository).save(entity);
    }

    @Test
    void update_shouldRejectDuplicateLabelWithoutSaving() {
        Category entity = new Category();
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(entity));
        when(categoryRepository.existsByLabelCategoryIgnoreCaseAndIdCategoryNot("History", 2L))
                .thenReturn(true);

        assertThatThrownBy(() -> categoryService.update(
                2L, new CategoryDTO(null, "History", null)))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Category already exists");

        verify(categoryRepository, never()).save(any());
        verifyNoInteractions(categoryMapper);
    }

    @Test
    void update_shouldThrowWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.update(
                404L, new CategoryDTO(null, "History", null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Category not found");

        verify(categoryRepository, never()).save(any());
        verifyNoInteractions(categoryMapper);
    }

    @Test
    void findAll_shouldMapAllCategories() {
        List<Category> entities = List.of(new Category());
        List<CategoryDTO> expected = List.of(new CategoryDTO(1L, "History", "World history"));
        when(categoryRepository.findAll()).thenReturn(entities);
        when(categoryMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(categoryService.findAll()).isEqualTo(expected);

        verify(categoryMapper).toDTOList(entities);
    }

    @Test
    void findByLabelCategory_shouldSearchAndMapResults() {
        List<Category> entities = List.of(new Category());
        List<CategoryDTO> expected = List.of(new CategoryDTO(1L, "History", "World history"));
        when(categoryRepository.findAllByLabelCategoryContainingIgnoreCase("hist"))
                .thenReturn(entities);
        when(categoryMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(categoryService.findByLabelCategory("hist")).isEqualTo(expected);

        verify(categoryRepository).findAllByLabelCategoryContainingIgnoreCase("hist");
        verify(categoryMapper).toDTOList(entities);
    }

    @Test
    void getCategoryById_shouldMapFoundCategory() {
        Category entity = new Category();
        CategoryDTO expected = new CategoryDTO(3L, "History", "World history");
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(categoryMapper.toDTO(entity)).thenReturn(expected);

        assertThat(categoryService.getCategoryById(3L)).isEqualTo(expected);
    }

    @Test
    void getCategoryById_shouldThrowWhenMissing() {
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Category not found");

        verifyNoInteractions(categoryMapper);
    }

    @Test
    void delete_shouldDeleteExistingCategoryById() {
        when(categoryRepository.existsById(5L)).thenReturn(true);

        categoryService.delete(5L);

        verify(categoryRepository).deleteById(5L);
    }

    @Test
    void delete_shouldThrowWhenCategoryDoesNotExist() {
        when(categoryRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> categoryService.delete(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Category not found");

        verify(categoryRepository, never()).deleteById(anyLong());
    }

    @Test
    void findAllQuestions_shouldMapMatchingQuestions() {
        List<Question> questions = List.of(new Question());
        List<QuestionResponseDTO> expected = List.of(
                new QuestionResponseDTO(1L, "Question", null, null, 30,
                        new DifficultyDTO(1L, "Expert"), List.of(), List.of(), List.of()));
        when(questionRepository.findAllByCategories_IdCategory(7L)).thenReturn(questions);
        when(questionMapper.toDTOList(questions)).thenReturn(expected);

        assertThat(categoryService.findAllQuestions(7L)).isEqualTo(expected);

        verify(questionRepository).findAllByCategories_IdCategory(7L);
        verify(questionMapper).toDTOList(questions);
    }

    @Test
    void findAllQuestions_shouldReturnMappedEmptyResults() {
        when(questionRepository.findAllByCategories_IdCategory(404L)).thenReturn(List.of());
        when(questionMapper.toDTOList(List.of())).thenReturn(List.of());

        assertThat(categoryService.findAllQuestions(404L)).isEmpty();

        verify(questionMapper).toDTOList(List.of());
    }
}
