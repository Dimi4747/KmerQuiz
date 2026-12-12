package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.mappers.GainMapper;
import com.example.kmerquiz.repositories.GainRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.TypeGain;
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
class GainServiceTest {

    @Mock
    private GainRepository gainRepository;

    @Mock
    private GainMapper gainMapper;

    @InjectMocks
    private GainService gainService;

    @Test
    void createGain_shouldMapSaveAndReturnGain() {
        GainDTO request = new GainDTO(null, 100.0, TypeGain.MONEY, "Cash prize");
        Gain entity = new Gain();
        Gain saved = new Gain();
        GainDTO expected = new GainDTO(1L, 100.0, TypeGain.MONEY, "Cash prize");
        when(gainMapper.toEntity(request)).thenReturn(entity);
        when(gainRepository.save(entity)).thenReturn(saved);
        when(gainMapper.toDTO(saved)).thenReturn(expected);

        assertThat(gainService.createGain(request)).isEqualTo(expected);

        verify(gainRepository).save(entity);
        verify(gainMapper).toDTO(saved);
    }

    @Test
    void updateGain_shouldMapUpdateSaveAndReturnExistingGain() {
        GainDTO request = new GainDTO(null, 250.0, TypeGain.DONATION, "Donation");
        Gain existing = new Gain();
        GainDTO expected = new GainDTO(2L, 250.0, TypeGain.DONATION, "Donation");
        when(gainRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(gainRepository.save(existing)).thenReturn(existing);
        when(gainMapper.toDTO(existing)).thenReturn(expected);

        assertThat(gainService.updateGain(2L, request)).isEqualTo(expected);

        verify(gainMapper).updateEntityFromDTO(request, existing);
        verify(gainRepository).save(existing);
    }

    @Test
    void updateGain_shouldThrowWhenGainDoesNotExist() {
        when(gainRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gainService.updateGain(
                404L, new GainDTO(null, 0.0, TypeGain.MONEY, "Cash prize")))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verifyNoInteractions(gainMapper);
        verify(gainRepository, never()).save(any());
    }

    @Test
    void getGainById_shouldMapFoundGain() {
        Gain entity = new Gain();
        GainDTO expected = new GainDTO(3L, 100.0, TypeGain.MONEY, "Cash prize");
        when(gainRepository.findById(3L)).thenReturn(Optional.of(entity));
        when(gainMapper.toDTO(entity)).thenReturn(expected);

        assertThat(gainService.getGainById(3L)).isEqualTo(expected);

        verify(gainMapper).toDTO(entity);
    }

    @Test
    void getGainById_shouldThrowWhenMissing() {
        when(gainRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gainService.getGainById(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verifyNoInteractions(gainMapper);
    }

    @Test
    void getAllGains_shouldMapRepositoryResults() {
        List<Gain> entities = List.of(new Gain());
        List<GainDTO> expected = List.of(
                new GainDTO(1L, 100.0, TypeGain.MONEY, "Cash prize"));
        when(gainRepository.findAll()).thenReturn(entities);
        when(gainMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(gainService.getAllGains()).isEqualTo(expected);

        verify(gainMapper).toDTOList(entities);
    }

    @Test
    void getGainsByType_shouldSearchAndMapResults() {
        List<Gain> entities = List.of(new Gain());
        List<GainDTO> expected = List.of(
                new GainDTO(1L, 100.0, TypeGain.MONEY, "Cash prize"));
        when(gainRepository.findByTypeGain(TypeGain.MONEY)).thenReturn(entities);
        when(gainMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(gainService.getGainsByType(TypeGain.MONEY)).isEqualTo(expected);

        verify(gainRepository).findByTypeGain(TypeGain.MONEY);
        verify(gainMapper).toDTOList(entities);
    }

    @Test
    void getGainsEligibleForScore_shouldSearchAndMapResults() {
        List<Gain> entities = List.of(new Gain());
        List<GainDTO> expected = List.of(
                new GainDTO(1L, 100.0, TypeGain.MONEY, "Cash prize"));
        when(gainRepository.findByScoreMinLessThanEqual(150.0)).thenReturn(entities);
        when(gainMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(gainService.getGainsEligibleForScore(150.0)).isEqualTo(expected);

        verify(gainRepository).findByScoreMinLessThanEqual(150.0);
        verify(gainMapper).toDTOList(entities);
    }

    @Test
    void deleteGain_shouldDeleteExistingGain() {
        when(gainRepository.existsById(5L)).thenReturn(true);

        gainService.deleteGain(5L);

        verify(gainRepository).deleteById(5L);
    }

    @Test
    void deleteGain_shouldThrowWhenMissing() {
        when(gainRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> gainService.deleteGain(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verify(gainRepository, never()).deleteById(anyLong());
    }
}
