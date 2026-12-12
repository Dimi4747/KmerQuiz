package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.ResponseRequestDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Response;
import com.example.kmerquiz.mappers.ResponseMapper;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.ResponceRepository;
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
class ResponseServiceTest {

    @Mock
    private ResponceRepository responseRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private ResponseMapper responseMapper;

    @InjectMocks
    private ResponseService responseService;

    @Test
    void save_shouldAttachQuestionAndReturnSavedResponse() {
        Question question = new Question();
        ResponseRequestDTO request = new ResponseRequestDTO("Correct", true);
        Response mapped = new Response();
        Response saved = new Response();
        ResponseResponseDTO expected = new ResponseResponseDTO(1L, "Correct", true);
        when(questionRepository.findById(7L)).thenReturn(Optional.of(question));
        when(responseMapper.toEntity(request)).thenReturn(mapped);
        when(responseRepository.save(mapped)).thenReturn(saved);
        when(responseMapper.toDTO(saved)).thenReturn(expected);

        assertThat(responseService.save(7L, request)).isEqualTo(expected);

        assertThat(mapped.getQuestion()).isSameAs(question);
        verify(responseRepository).save(mapped);
        verify(responseMapper).toDTO(saved);
    }

    @Test
    void save_shouldThrowWhenQuestionDoesNotExist() {
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responseService.save(
                404L, new ResponseRequestDTO("Correct", true)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found");

        verifyNoInteractions(responseMapper, responseRepository);
    }

    @Test
    void update_shouldChangeLabelAndCorrectFlagAndSave() {
        Response entity = new Response();
        entity.setLabelResponse("Old answer");
        entity.setCorrect(false);
        ResponseRequestDTO request = new ResponseRequestDTO("Correct", true);
        ResponseResponseDTO expected = new ResponseResponseDTO(3L, "Correct", true);
        when(responseRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(responseRepository.save(entity)).thenReturn(entity);
        when(responseMapper.toDTO(entity)).thenReturn(expected);

        assertThat(responseService.update(3L, request)).isEqualTo(expected);
        assertThat(entity.getLabelResponse()).isEqualTo("Correct");
        assertThat(entity.isCorrect()).isTrue();
        verify(responseRepository).save(entity);
    }

    @Test
    void update_shouldThrowWhenResponseDoesNotExist() {
        when(responseRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responseService.update(
                404L, new ResponseRequestDTO("Correct", true)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Response not found");

        verify(responseRepository, never()).save(any());
        verifyNoInteractions(responseMapper);
    }

    @Test
    void findById_shouldMapFoundResponse() {
        Response entity = new Response();
        ResponseResponseDTO expected = new ResponseResponseDTO(5L, "Correct", true);
        when(responseRepository.findById(5L)).thenReturn(Optional.of(entity));
        when(responseMapper.toDTO(entity)).thenReturn(expected);

        assertThat(responseService.findById(5L)).isEqualTo(expected);

        verify(responseMapper).toDTO(entity);
    }

    @Test
    void findById_shouldThrowWhenResponseDoesNotExist() {
        when(responseRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responseService.findById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Response not found");

        verifyNoInteractions(responseMapper);
    }

    @Test
    void findAllByQuestion_shouldMapResponsesForExistingQuestion() {
        List<Response> entities = List.of(new Response());
        List<ResponseResponseDTO> expected = List.of(new ResponseResponseDTO(1L, "Correct", true));
        when(questionRepository.existsById(7L)).thenReturn(true);
        when(responseRepository.findAllByQuestion_IdQuestion(7L)).thenReturn(entities);
        when(responseMapper.toResponseDTOList(entities)).thenReturn(expected);

        assertThat(responseService.findAllByQuestion(7L)).isEqualTo(expected);

        verify(responseRepository).findAllByQuestion_IdQuestion(7L);
        verify(responseMapper).toResponseDTOList(entities);
    }

    @Test
    void findAllByQuestion_shouldThrowWhenQuestionDoesNotExist() {
        when(questionRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> responseService.findAllByQuestion(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found");

        verifyNoInteractions(responseMapper);
        verify(responseRepository, never()).findAllByQuestion_IdQuestion(anyLong());
    }

    @Test
    void deleteById_shouldDeleteExistingResponse() {
        when(responseRepository.existsById(6L)).thenReturn(true);

        responseService.deleteById(6L);

        verify(responseRepository).deleteById(6L);
    }

    @Test
    void deleteById_shouldThrowWhenResponseDoesNotExist() {
        when(responseRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> responseService.deleteById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Response not found");

        verify(responseRepository, never()).deleteById(anyLong());
    }
}
