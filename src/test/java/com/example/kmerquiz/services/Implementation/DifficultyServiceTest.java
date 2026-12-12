package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.mappers.DifficultyMapper;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.repositories.DifficultyRepository;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class DifficultyServiceTest {

    @Mock
    private DifficultyRepository difficultyRepository;

    @Mock
    private DifficultyMapper difficultyMapper;

    @Mock
    private QuestionMapper questionMapper;

    @InjectMocks
    private DifficultyService difficultyService;

    @Test
    void save_shouldClearIdAndReturnSavedDifficulty() {
        DifficultyDTO request = new DifficultyDTO(42L, "Expert");
        Difficulty entity = new Difficulty();
        entity.setIdDifficulty(42L);
        Difficulty saved = new Difficulty();
        saved.setIdDifficulty(1L);
        DifficultyDTO expected = new DifficultyDTO(1L, "Expert");

        when(difficultyRepository.existsByLabelDifficultyIgnoreCase("Expert")).thenReturn(false);
        when(difficultyMapper.toEntity(request)).thenReturn(entity);
        when(difficultyRepository.save(entity)).thenReturn(saved);
        when(difficultyMapper.toDTO(saved)).thenReturn(expected);

        DifficultyDTO result = difficultyService.save(request);

        assertThat(result).isEqualTo(expected);
        assertThat(entity.getIdDifficulty()).isNull();
        verify(difficultyRepository).save(entity);
        verify(difficultyMapper).toDTO(saved);
    }

    @Test
    void save_shouldRejectDuplicateLabelWithoutMappingOrSaving() {
        DifficultyDTO request = new DifficultyDTO(null, "Expert");
        when(difficultyRepository.existsByLabelDifficultyIgnoreCase("Expert")).thenReturn(true);

        assertThatThrownBy(() -> difficultyService.save(request))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Difficulty already exists");

        verifyNoInteractions(difficultyMapper);
        verify(difficultyRepository, never()).save(any());
    }

    @Test
    void getDifficultyById_shouldMapFoundDifficulty() {
        Difficulty entity = new Difficulty();
        DifficultyDTO expected = new DifficultyDTO(4L, "Expert");
        when(difficultyRepository.findById(4L)).thenReturn(Optional.of(entity));
        when(difficultyMapper.toDTO(entity)).thenReturn(expected);

        assertThat(difficultyService.getDifficultyById(4L)).isEqualTo(expected);

        verify(difficultyMapper).toDTO(entity);
    }

    @Test
    void getDifficultyById_shouldThrowWhenMissing() {
        when(difficultyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> difficultyService.getDifficultyById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found");

        verifyNoInteractions(difficultyMapper);
    }

    @Test
    void update_shouldChangeLabelAndSaveExistingDifficulty() {
        Difficulty entity = new Difficulty();
        entity.setIdDifficulty(3L);
        entity.setLabelDifficulty("Beginner");
        DifficultyDTO request = new DifficultyDTO(3L, "Expert");
        DifficultyDTO expected = new DifficultyDTO(3L, "Expert");
        when(difficultyRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(difficultyRepository.existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot("Expert", 3L))
                .thenReturn(false);
        when(difficultyRepository.save(entity)).thenReturn(entity);
        when(difficultyMapper.toDTO(entity)).thenReturn(expected);

        DifficultyDTO result = difficultyService.update(request);

        assertThat(result).isEqualTo(expected);
        assertThat(entity.getLabelDifficulty()).isEqualTo("Expert");
        verify(difficultyRepository).save(entity);
    }

    @Test
    void update_shouldRejectDuplicateLabelWithoutSaving() {
        Difficulty entity = new Difficulty();
        entity.setIdDifficulty(3L);
        DifficultyDTO request = new DifficultyDTO(3L, "Expert");
        when(difficultyRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(difficultyRepository.existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot("Expert", 3L))
                .thenReturn(true);

        assertThatThrownBy(() -> difficultyService.update(request))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Difficulty already exists");

        verify(difficultyRepository, never()).save(any());
        verifyNoInteractions(difficultyMapper);
    }

    @Test
    void update_shouldThrowWhenDifficultyDoesNotExist() {
        when(difficultyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> difficultyService.update(new DifficultyDTO(404L, "Expert")))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found");

        verify(difficultyRepository, never()).save(any());
        verifyNoInteractions(difficultyMapper);
    }

    @Test
    void getByLabelDifficulty_shouldMapRepositoryResults() {
        List<Difficulty> entities = List.of(new Difficulty());
        List<DifficultyDTO> expected = List.of(new DifficultyDTO(1L, "Expert"));
        when(difficultyRepository.findAllByLabelDifficultyContainingIgnoreCase("exp"))
                .thenReturn(entities);
        when(difficultyMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(difficultyService.getByLabelDifficulty("exp")).isEqualTo(expected);

        verify(difficultyRepository).findAllByLabelDifficultyContainingIgnoreCase("exp");
        verify(difficultyMapper).toDTOList(entities);
    }

    @Test
    void deleteByLabelDifficulty_shouldDeleteFoundDifficulty() {
        Difficulty entity = new Difficulty();
        when(difficultyRepository.findByLabelDifficultyIgnoreCase("Expert"))
                .thenReturn(Optional.of(entity));

        difficultyService.deleteByLabelDifficulty("Expert");

        verify(difficultyRepository).delete(entity);
    }

    @Test
    void deleteByLabelDifficulty_shouldThrowWhenMissing() {
        when(difficultyRepository.findByLabelDifficultyIgnoreCase("Unknown"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> difficultyService.deleteByLabelDifficulty("Unknown"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found");

        verify(difficultyRepository, never()).delete(any(Difficulty.class));
    }

    @Test
    void deleteById_shouldDeleteFoundDifficulty() {
        Difficulty entity = new Difficulty();
        when(difficultyRepository.findById(5L)).thenReturn(Optional.of(entity));

        difficultyService.deleteById(5L);

        verify(difficultyRepository).delete(entity);
    }

    @Test
    void deleteById_shouldThrowWhenMissing() {
        when(difficultyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> difficultyService.deleteById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Difficulty not found");

        verify(difficultyRepository, never()).delete(any(Difficulty.class));
    }

    @Test
    void findAllQuestions_shouldReturnEmptyWhenDifficultyHasNoQuestions() {
        Difficulty entity = new Difficulty();
        entity.setQuestions(null);
        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(entity));

        assertThat(difficultyService.findAllQuestions(1L)).isEmpty();

        verifyNoInteractions(questionMapper);
    }

    @Test
    void findAllQuestions_shouldMapQuestions() {
        Difficulty entity = new Difficulty();
        List<Question> questions = List.of(new Question());
        List<QuestionResponseDTO> expected = List.of(mock(QuestionResponseDTO.class));
        entity.setQuestions(questions);
        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(questionMapper.toDTOList(questions)).thenReturn(expected);

        assertThat(difficultyService.findAllQuestions(1L)).isEqualTo(expected);

        verify(questionMapper).toDTOList(questions);
    }

    @Test
    void findAllQuestions_shouldThrowWhenDifficultyIsMissing() {
        when(difficultyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> difficultyService.findAllQuestions(404L))
                .isInstanceOf(RessourceNotFoundException.class);

        verifyNoInteractions(questionMapper);
    }

    @Test
    void create_shouldUseSaveAndReturnCreatedDifficulty() {
        DifficultyDTO request = new DifficultyDTO(null, "Expert");
        Difficulty entity = new Difficulty();
        DifficultyDTO expected = new DifficultyDTO(1L, "Expert");
        when(difficultyRepository.existsByLabelDifficultyIgnoreCase("Expert")).thenReturn(false);
        when(difficultyMapper.toEntity(request)).thenReturn(entity);
        when(difficultyRepository.save(entity)).thenReturn(entity);
        when(difficultyMapper.toDTO(entity)).thenReturn(expected);

        assertThat(difficultyService.create(request)).isEqualTo(expected);

        verify(difficultyRepository).save(entity);
    }

    @Test
    void getAll_shouldMapAllRepositoryResults() {
        List<Difficulty> entities = List.of(new Difficulty());
        List<DifficultyDTO> expected = List.of(new DifficultyDTO(1L, "Expert"));
        when(difficultyRepository.findAll()).thenReturn(entities);
        when(difficultyMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(difficultyService.getAll()).isEqualTo(expected);

        verify(difficultyMapper).toDTOList(entities);
    }

    @Test
    void getById_shouldReturnFoundDifficulty() {
        Difficulty entity = new Difficulty();
        DifficultyDTO expected = new DifficultyDTO(7L, "Expert");
        when(difficultyRepository.findById(7L)).thenReturn(Optional.of(entity));
        when(difficultyMapper.toDTO(entity)).thenReturn(expected);

        assertThat(difficultyService.getById(7L)).isEqualTo(expected);
    }

    @Test
    void updateWithId_shouldUsePathIdInsteadOfDtoId() {
        Difficulty entity = new Difficulty();
        entity.setIdDifficulty(8L);
        DifficultyDTO request = new DifficultyDTO(9L, "Expert");
        when(difficultyRepository.findById(8L)).thenReturn(Optional.of(entity));
        when(difficultyRepository.existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot("Expert", 8L))
                .thenReturn(false);
        when(difficultyRepository.save(entity)).thenReturn(entity);
        when(difficultyMapper.toDTO(entity)).thenReturn(new DifficultyDTO(8L, "Expert"));

        assertThat(difficultyService.update(8L, request).IdDifficulty()).isEqualTo(8L);

        ArgumentCaptor<Difficulty> captor = ArgumentCaptor.forClass(Difficulty.class);
        verify(difficultyRepository).save(captor.capture());
        assertThat(captor.getValue().getLabelDifficulty()).isEqualTo("Expert");
    }
}
