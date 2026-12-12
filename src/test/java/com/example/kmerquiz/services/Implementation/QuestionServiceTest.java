package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionRequestDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Response;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.mappers.ResponseMapper;
import com.example.kmerquiz.repositories.CategoryRepository;
import com.example.kmerquiz.repositories.DifficultyRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.ResponceRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.TypeRessources;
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
class QuestionServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private DifficultyRepository difficultyRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ResponceRepository responseRepository;

    @Mock
    private QuestionMapper questionMapper;

    @Mock
    private ResponseMapper responseMapper;

    @InjectMocks
    private QuestionService questionService;

    private QuestionRequestDTO request(List<Long> categoryIds) {
        return new QuestionRequestDTO("Question text", null, null, 30, 2L, categoryIds);
    }

    private QuestionResponseDTO baseDTO(long id) {
        return new QuestionResponseDTO(id, "Question text", null, null, 30,
                new DifficultyDTO(2L, "Expert"),
                List.of(new CategoryDTO(3L, "History", null)),
                null, null);
    }

    private QuestionResponseDTO detailedDTO(long id, List<ResponseResponseDTO> responses) {
        return new QuestionResponseDTO(id, "Question text", null, null, 30,
                new DifficultyDTO(2L, "Expert"),
                List.of(new CategoryDTO(3L, "History", null)),
                responses, List.of());
    }

    private void stubDetailedMapping(
            Question question,
            List<Response> responseEntities,
            List<ResponseResponseDTO> responseDTOs
    ) {
        when(questionMapper.toDTO(question)).thenReturn(baseDTO(question.getIdQuestion()));
        when(responseRepository.findByQuestion_IdQuestion(question.getIdQuestion()))
                .thenReturn(responseEntities);
        when(responseMapper.toResponseDTOList(responseEntities)).thenReturn(responseDTOs);
    }

    @Test
    void createQuestion_shouldResolveRelationsSaveAndReturnDetailedQuestion() {
        QuestionRequestDTO request = request(List.of(3L));
        Difficulty difficulty = new Difficulty();
        Category category = new Category();
        Question mapped = new Question();
        Question saved = new Question();
        saved.setIdQuestion(10L);
        List<Response> responseEntities = List.of(new Response());
        List<ResponseResponseDTO> responseDTOs = List.of(
                new ResponseResponseDTO(1L, "Answer", true));
        when(difficultyRepository.findById(2L)).thenReturn(Optional.of(difficulty));
        when(categoryRepository.findAllById(List.of(3L))).thenReturn(List.of(category));
        when(questionMapper.toEntity(request)).thenReturn(mapped);
        when(questionRepository.save(mapped)).thenReturn(saved);
        stubDetailedMapping(saved, responseEntities, responseDTOs);

        assertThat(questionService.createQuestion(request))
                .isEqualTo(detailedDTO(10L, responseDTOs));

        assertThat(mapped.getDifficulty()).isSameAs(difficulty);
        assertThat(mapped.getCategories()).containsExactly(category);
        verify(questionRepository).save(mapped);
    }

    @Test
    void createQuestion_shouldThrowWhenDifficultyDoesNotExist() {
        when(difficultyRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.createQuestion(request(List.of(3L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found: idDifficulty=2");

        verifyNoInteractions(categoryRepository, questionMapper, responseRepository, responseMapper);
        verify(questionRepository, never()).save(any());
    }

    @Test
    void createQuestion_shouldRejectMissingCategoryIds() {
        when(difficultyRepository.findById(2L)).thenReturn(Optional.of(new Difficulty()));
        when(categoryRepository.findAllById(List.of(3L, 4L))).thenReturn(List.of(new Category()));

        assertThatThrownBy(() -> questionService.createQuestion(request(List.of(3L, 4L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("One or more categories not found: [3, 4]");

        verifyNoInteractions(questionMapper, responseRepository, responseMapper);
        verify(questionRepository, never()).save(any());
    }

    @Test
    void updateQuestion_shouldUpdateRelationsAndReturnDetailedQuestion() {
        QuestionRequestDTO request = request(List.of(3L));
        Question existing = new Question();
        existing.setIdQuestion(10L);
        Difficulty difficulty = new Difficulty();
        Category category = new Category();
        List<Response> responseEntities = List.of();
        List<ResponseResponseDTO> responseDTOs = List.of();
        when(questionRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(difficultyRepository.findById(2L)).thenReturn(Optional.of(difficulty));
        when(categoryRepository.findAllById(List.of(3L))).thenReturn(List.of(category));
        when(questionRepository.save(existing)).thenReturn(existing);
        stubDetailedMapping(existing, responseEntities, responseDTOs);

        assertThat(questionService.updateQuestion(10L, request))
                .isEqualTo(detailedDTO(10L, responseDTOs));

        verify(questionMapper).updateEntityFromDTO(request, existing);
        assertThat(existing.getDifficulty()).isSameAs(difficulty);
        assertThat(existing.getCategories()).containsExactly(category);
        verify(questionRepository).save(existing);
    }

    @Test
    void updateQuestion_shouldThrowWhenQuestionDoesNotExist() {
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.updateQuestion(404L, request(List.of(3L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verifyNoInteractions(difficultyRepository, categoryRepository, questionMapper,
                responseRepository, responseMapper);
        verify(questionRepository, never()).save(any());
    }

    @Test
    void updateQuestion_shouldThrowWhenDifficultyDoesNotExist() {
        when(questionRepository.findById(10L)).thenReturn(Optional.of(new Question()));
        when(difficultyRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.updateQuestion(10L, request(List.of(3L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found: idDifficulty=2");

        verifyNoInteractions(categoryRepository, questionMapper, responseRepository, responseMapper);
        verify(questionRepository, never()).save(any());
    }

    @Test
    void updateQuestion_shouldRejectMissingCategoryIdsWithoutChangingQuestion() {
        Question existing = new Question();
        when(questionRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(difficultyRepository.findById(2L)).thenReturn(Optional.of(new Difficulty()));
        when(categoryRepository.findAllById(List.of(3L))).thenReturn(List.of());

        assertThatThrownBy(() -> questionService.updateQuestion(10L, request(List.of(3L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("One or more categories not found: [3]");

        verify(questionMapper, never()).updateEntityFromDTO(any(), any());
        verify(questionRepository, never()).save(any());
        verifyNoInteractions(responseRepository, responseMapper);
    }

    @Test
    void getQuestionById_shouldReturnDetailedQuestion() {
        Question question = new Question();
        question.setIdQuestion(10L);
        List<ResponseResponseDTO> responseDTOs = List.of(
                new ResponseResponseDTO(1L, "Answer", true));
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));
        stubDetailedMapping(question, List.of(new Response()), responseDTOs);

        assertThat(questionService.getQuestionById(10L))
                .isEqualTo(detailedDTO(10L, responseDTOs));
    }

    @Test
    void getQuestionById_shouldThrowWhenMissing() {
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> questionService.getQuestionById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verifyNoInteractions(questionMapper, responseMapper, responseRepository);
    }

    @Test
    void getAllQuestions_shouldReturnDetailedQuestions() {
        Question first = new Question();
        first.setIdQuestion(1L);
        Question second = new Question();
        second.setIdQuestion(2L);
        when(questionRepository.findAll()).thenReturn(List.of(first, second));
        stubDetailedMapping(first, List.of(), List.of());
        stubDetailedMapping(second, List.of(), List.of());

        assertThat(questionService.getAllQuestions())
                .containsExactly(detailedDTO(1L, List.of()), detailedDTO(2L, List.of()));
    }

    @Test
    void getQuestionsByDifficulty_shouldReturnDetailedMatches() {
        Question question = new Question();
        question.setIdQuestion(10L);
        when(questionRepository.findByDifficulty_IdDifficulty(2L)).thenReturn(List.of(question));
        stubDetailedMapping(question, List.of(), List.of());

        assertThat(questionService.getQuestionsByDifficulty(2L))
                .containsExactly(detailedDTO(10L, List.of()));

        verify(questionRepository).findByDifficulty_IdDifficulty(2L);
    }

    @Test
    void getQuestionsByCategory_shouldReturnDetailedMatches() {
        Question question = new Question();
        question.setIdQuestion(10L);
        when(questionRepository.findByCategories_IdCategory(3L)).thenReturn(List.of(question));
        stubDetailedMapping(question, List.of(), List.of());

        assertThat(questionService.getQuestionsByCategory(3L))
                .containsExactly(detailedDTO(10L, List.of()));

        verify(questionRepository).findByCategories_IdCategory(3L);
    }

    @Test
    void detailedMapping_shouldReplaceNullResponseAndResourceListsWithEmptyLists() {
        Question question = new Question();
        question.setIdQuestion(10L);
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));
        when(questionMapper.toDTO(question)).thenReturn(baseDTO(10L));
        when(responseRepository.findByQuestion_IdQuestion(10L)).thenReturn(List.of());
        when(responseMapper.toResponseDTOList(List.of())).thenReturn(null);

        QuestionResponseDTO result = questionService.getQuestionById(10L);

        assertThat(result.responses()).isEmpty();
        assertThat(result.ressources()).isEmpty();
    }

    @Test
    void detailedMapping_shouldPreserveNonNullResourceList() {
        Question question = new Question();
        question.setIdQuestion(10L);
        RessourceResponseDTO resource = new RessourceResponseDTO(
                "https://example.test/resource", null, "png",
                TypeRessources.IMAGE, null, null);
        QuestionResponseDTO mapped = new QuestionResponseDTO(
                10L, "Question text", null, null, 30,
                new DifficultyDTO(2L, "Expert"),
                List.of(new CategoryDTO(3L, "History", null)),
                List.of(), List.of(resource));
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));
        when(questionMapper.toDTO(question)).thenReturn(mapped);
        when(responseRepository.findByQuestion_IdQuestion(10L)).thenReturn(List.of());
        when(responseMapper.toResponseDTOList(List.of())).thenReturn(List.of());

        QuestionResponseDTO result = questionService.getQuestionById(10L);

        assertThat(result.ressources()).containsExactly(resource);
    }

    @Test
    void deleteQuestion_shouldDeleteExistingQuestion() {
        when(questionRepository.existsById(10L)).thenReturn(true);

        questionService.deleteQuestion(10L);

        verify(questionRepository).deleteById(10L);
    }

    @Test
    void deleteQuestion_shouldThrowWhenMissing() {
        when(questionRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> questionService.deleteQuestion(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verify(questionRepository, never()).deleteById(anyLong());
    }
}
