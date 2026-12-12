package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.RessourceRequestDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Resources;
import com.example.kmerquiz.mappers.RessourceMapper;
import com.example.kmerquiz.repositories.GainRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.RessourceRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.TypeRessources;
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
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class RessourcesServiceTest {

    @Mock
    private RessourceRepository ressourceRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private GainRepository gainRepository;

    @Mock
    private RessourceMapper ressourceMapper;

    @InjectMocks
    private RessourcesService ressourcesService;

    private RessourceRequestDTO request(Long idQuestion, Long idGain) {
        return new RessourceRequestDTO(99L, "https://example.test/resource", "A resource",
                "mp4", TypeRessources.VIDEO, idQuestion, idGain);
    }

    private RessourceResponseDTO response(Long idQuestion, Long idGain) {
        return new RessourceResponseDTO("https://example.test/resource", "A resource",
                "mp4", TypeRessources.VIDEO, idQuestion, idGain);
    }

    @Test
    void createRessource_shouldSaveWithoutOptionalAssociations() {
        RessourceRequestDTO request = request(null, null);
        Resources entity = new Resources();
        Resources saved = new Resources();
        RessourceResponseDTO expected = response(null, null);
        when(ressourceMapper.toEntity(request)).thenReturn(entity);
        when(ressourceRepository.save(entity)).thenReturn(saved);
        when(ressourceMapper.toResponseDTO(saved)).thenReturn(expected);

        assertThat(ressourcesService.createRessource(request)).isEqualTo(expected);

        assertThat(entity.getQuestion()).isNull();
        assertThat(entity.getGain()).isNull();
        verifyNoInteractions(questionRepository, gainRepository);
        verify(ressourceRepository).save(entity);
    }

    @Test
    void createRessource_shouldResolveAndAttachOptionalAssociations() {
        RessourceRequestDTO request = request(4L, 6L);
        Question question = new Question();
        Gain gain = new Gain();
        Resources entity = new Resources();
        Resources saved = new Resources();
        when(questionRepository.findById(4L)).thenReturn(Optional.of(question));
        when(gainRepository.findById(6L)).thenReturn(Optional.of(gain));
        when(ressourceMapper.toEntity(request)).thenReturn(entity);
        when(ressourceRepository.save(entity)).thenReturn(saved);
        when(ressourceMapper.toResponseDTO(saved)).thenReturn(response(4L, 6L));

        assertThat(ressourcesService.createRessource(request)).isEqualTo(response(4L, 6L));

        ArgumentCaptor<Resources> captor = ArgumentCaptor.forClass(Resources.class);
        verify(ressourceRepository).save(captor.capture());
        assertThat(captor.getValue().getQuestion()).isSameAs(question);
        assertThat(captor.getValue().getGain()).isSameAs(gain);
    }

    @Test
    void createRessource_shouldThrowWhenQuestionDoesNotExist() {
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.createRessource(request(404L, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verifyNoInteractions(gainRepository, ressourceRepository, ressourceMapper);
    }

    @Test
    void createRessource_shouldThrowWhenGainDoesNotExist() {
        when(gainRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.createRessource(request(null, 404L)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verifyNoInteractions(questionRepository, ressourceRepository, ressourceMapper);
    }

    @Test
    void updateRessource_shouldUpdateFieldsAndReplaceAssociations() {
        RessourceRequestDTO request = request(4L, 6L);
        Resources existing = new Resources();
        Question question = new Question();
        Gain gain = new Gain();
        when(ressourceRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(questionRepository.findById(4L)).thenReturn(Optional.of(question));
        when(gainRepository.findById(6L)).thenReturn(Optional.of(gain));
        when(ressourceRepository.save(existing)).thenReturn(existing);
        when(ressourceMapper.toResponseDTO(existing)).thenReturn(response(4L, 6L));

        assertThat(ressourcesService.updateRessource(2L, request))
                .isEqualTo(response(4L, 6L));

        verify(ressourceMapper).updateEntityFromDTO(request, existing);
        assertThat(existing.getQuestion()).isSameAs(question);
        assertThat(existing.getGain()).isSameAs(gain);
        verify(ressourceRepository).save(existing);
    }

    @Test
    void updateRessource_shouldThrowWhenResourceDoesNotExist() {
        when(ressourceRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.updateRessource(404L, request(null, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Ressource not found: idRessources=404");

        verifyNoInteractions(questionRepository, gainRepository, ressourceMapper);
        verify(ressourceRepository, never()).save(any());
    }

    @Test
    void updateRessource_shouldThrowWhenQuestionDoesNotExist() {
        when(ressourceRepository.findById(2L)).thenReturn(Optional.of(new Resources()));
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.updateRessource(2L, request(404L, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verify(ressourceMapper, never()).updateEntityFromDTO(any(), any());
        verify(ressourceRepository, never()).save(any());
    }

    @Test
    void updateRessource_shouldThrowWhenGainDoesNotExist() {
        when(ressourceRepository.findById(2L)).thenReturn(Optional.of(new Resources()));
        when(gainRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.updateRessource(2L, request(null, 404L)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verify(ressourceMapper, never()).updateEntityFromDTO(any(), any());
        verify(ressourceRepository, never()).save(any());
    }

    @Test
    void getRessourceById_shouldMapFoundResource() {
        Resources entity = new Resources();
        RessourceResponseDTO expected = response(null, null);
        when(ressourceRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(ressourceMapper.toResponseDTO(entity)).thenReturn(expected);

        assertThat(ressourcesService.getRessourceById(3L)).isEqualTo(expected);

        verify(ressourceMapper).toResponseDTO(entity);
    }

    @Test
    void getRessourceById_shouldThrowWhenMissing() {
        when(ressourceRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ressourcesService.getRessourceById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Ressource not found: idRessources=404");

        verifyNoInteractions(ressourceMapper);
    }

    @Test
    void getAllRessources_shouldMapRepositoryResults() {
        List<Resources> entities = List.of(new Resources());
        List<RessourceResponseDTO> expected = List.of(response(null, null));
        when(ressourceRepository.findAll()).thenReturn(entities);
        when(ressourceMapper.toResponseDTOList(entities)).thenReturn(expected);

        assertThat(ressourcesService.getAllRessources()).isEqualTo(expected);

        verify(ressourceMapper).toResponseDTOList(entities);
    }

    @Test
    void getRessourcesByType_shouldSearchAndMapResults() {
        List<Resources> entities = List.of(new Resources());
        List<RessourceResponseDTO> expected = List.of(response(null, null));
        when(ressourceRepository.findByTypeRessources(TypeRessources.VIDEO)).thenReturn(entities);
        when(ressourceMapper.toResponseDTOList(entities)).thenReturn(expected);

        assertThat(ressourcesService.getRessourcesByType(TypeRessources.VIDEO)).isEqualTo(expected);

        verify(ressourceRepository).findByTypeRessources(TypeRessources.VIDEO);
        verify(ressourceMapper).toResponseDTOList(entities);
    }

    @Test
    void getRessourcesByQuestion_shouldSearchAndMapResults() {
        List<Resources> entities = List.of(new Resources());
        List<RessourceResponseDTO> expected = List.of(response(4L, null));
        when(ressourceRepository.findByQuestion_IdQuestion(4L)).thenReturn(entities);
        when(ressourceMapper.toResponseDTOList(entities)).thenReturn(expected);

        assertThat(ressourcesService.getRessourcesByQuestion(4L)).isEqualTo(expected);

        verify(ressourceRepository).findByQuestion_IdQuestion(4L);
        verify(ressourceMapper).toResponseDTOList(entities);
    }

    @Test
    void getRessourcesByGain_shouldSearchAndMapResults() {
        List<Resources> entities = List.of(new Resources());
        List<RessourceResponseDTO> expected = List.of(response(null, 6L));
        when(ressourceRepository.findByGain_IdGain(6L)).thenReturn(entities);
        when(ressourceMapper.toResponseDTOList(entities)).thenReturn(expected);

        assertThat(ressourcesService.getRessourcesByGain(6L)).isEqualTo(expected);

        verify(ressourceRepository).findByGain_IdGain(6L);
        verify(ressourceMapper).toResponseDTOList(entities);
    }

    @Test
    void deleteRessource_shouldDeleteExistingResource() {
        when(ressourceRepository.existsById(8L)).thenReturn(true);

        ressourcesService.deleteRessource(8L);

        verify(ressourceRepository).deleteById(8L);
    }

    @Test
    void deleteRessource_shouldThrowWhenMissing() {
        when(ressourceRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> ressourcesService.deleteRessource(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Ressource not found: idRessources=404");

        verify(ressourceRepository, never()).deleteById(anyLong());
    }
}
