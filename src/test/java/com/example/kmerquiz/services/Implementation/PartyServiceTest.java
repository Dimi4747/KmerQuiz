
package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.PartyRequestDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.mappers.PartyMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.PlayStatus;

import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class PartyServiceTest {

    @Mock
    PartyRepository partyRepository;

    @Mock
    PartyMapper partyMapper;

    @Mock
    UserPartyRepository userPartyRepository;

    @InjectMocks
    PartyService partyService;

    private PartyRequestDTO request() {
        return new PartyRequestDTO(4, PlayStatus.NOT_STANDBY);
    }

    // ---------- createParty ----------

    @Test
    @DisplayName("createParty : convertit et enregistre la partie")
    void createParty_shouldSaveParty() {
        PartyRequestDTO request = request();
        Party party = new Party();
        PartyResponseDTO response = mock(PartyResponseDTO.class);

        when(partyMapper.toEntity(request)).thenReturn(party);
        when(partyRepository.save(party)).thenReturn(party);
        when(partyMapper.toResponseDTO(party)).thenReturn(response);

        PartyResponseDTO result = partyService.createParty(request);

        assertThat(result).isSameAs(response);
        verify(partyRepository).save(party);
        verify(partyMapper).toResponseDTO(party);
    }

    // ---------- updateParty ----------

    @Test
    @DisplayName("updateParty : modifie une partie existante")
    void updateParty_shouldUpdateExistingParty() {
        Long codeParty = 1L;
        Party existing = new Party();
        PartyResponseDTO response = mock(PartyResponseDTO.class);

        when(partyRepository.findById(codeParty))
                .thenReturn(Optional.of(existing));
        when(partyRepository.save(existing)).thenReturn(existing);
        when(partyMapper.toResponseDTO(existing)).thenReturn(response);

        PartyResponseDTO result =
                partyService.updateParty(codeParty, request());

        assertThat(result).isSameAs(response);
        verify(partyMapper).updateEntityFromDTO(request(), existing);
        verify(partyRepository).save(existing);
    }

    @Test
    @DisplayName("updateParty : exception si la partie n'existe pas")
    void updateParty_shouldThrow_whenPartyDoesNotExist() {
        when(partyRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                partyService.updateParty(99L, request()))
                .isInstanceOf(RessourceNotFoundException.class);

        verify(partyRepository, never()).save(any());
        verifyNoInteractions(partyMapper);
    }

    // ---------- getPartyById ----------

    @Test
    @DisplayName("getPartyById : retourne la partie trouvée")
    void getPartyById_shouldReturnParty() {
        Party party = new Party();
        PartyResponseDTO response = mock(PartyResponseDTO.class);

        when(partyRepository.findById(1L))
                .thenReturn(Optional.of(party));
        when(partyMapper.toResponseDTO(party))
                .thenReturn(response);

        PartyResponseDTO result = partyService.getPartyById(1L);

        assertThat(result).isSameAs(response);
    }

    @Test
    @DisplayName("getPartyById : exception si la partie est absente")
    void getPartyById_shouldThrow_whenPartyDoesNotExist() {
        when(partyRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                partyService.getPartyById(99L))
                .isInstanceOf(RessourceNotFoundException.class);

        verifyNoInteractions(partyMapper);
    }

    @Test
    @DisplayName("getAllParties : convertit toutes les parties")
    void getAllParties_shouldMapRepositoryResults() {
        List<Party> parties = List.of(new Party());
        List<PartyResponseDTO> expected = List.of(mock(PartyResponseDTO.class));
        when(partyRepository.findAll()).thenReturn(parties);
        when(partyMapper.toResponseDTOList(parties)).thenReturn(expected);

        assertThat(partyService.getAllParties()).isEqualTo(expected);

        verify(partyMapper).toResponseDTOList(parties);
    }

    @Test
    @DisplayName("getPartiesByStatus : filtre par statut et convertit le résultat")
    void getPartiesByStatus_shouldSearchAndMapResults() {
        List<Party> parties = List.of(new Party());
        List<PartyResponseDTO> expected = List.of(mock(PartyResponseDTO.class));
        when(partyRepository.findByPlayStatus(PlayStatus.IN_PROGRESS)).thenReturn(parties);
        when(partyMapper.toResponseDTOList(parties)).thenReturn(expected);

        assertThat(partyService.getPartiesByStatus(PlayStatus.IN_PROGRESS)).isEqualTo(expected);

        verify(partyRepository).findByPlayStatus(PlayStatus.IN_PROGRESS);
        verify(partyMapper).toResponseDTOList(parties);
    }

    // ---------- deleteParty ----------

    @Test
    @DisplayName("deleteParty : refuse la suppression si des participants existent")
    void deleteParty_shouldNotDelete_whenParticipantsExist() {
        when(partyRepository.existsById(1L)).thenReturn(true);
        when(userPartyRepository.countByIdUserParty_idParty(1L))
                .thenReturn(3L);

        partyService.deleteParty(1L);

        verify(partyRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("deleteParty : supprime la partie sans participant")
    void deleteParty_shouldDelete_whenNoParticipantsExist() {
        when(partyRepository.existsById(1L)).thenReturn(true);
        when(userPartyRepository.countByIdUserParty_idParty(1L))
                .thenReturn(0L);

        partyService.deleteParty(1L);

        verify(partyRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteParty : exception si la partie n'existe pas")
    void deleteParty_shouldThrow_whenPartyDoesNotExist() {
        when(partyRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() ->
                partyService.deleteParty(99L))
                .isInstanceOf(RessourceNotFoundException.class);

        verifyNoInteractions(userPartyRepository);
        verify(partyRepository, never()).deleteById(anyLong());
    }

    // ---------- updatePartyStatus ----------

    @Test
    @DisplayName("updatePartyStatus : modifie le statut de la partie")
    void updatePartyStatus_shouldUpdateStatus() {
        Party party = new Party();
        party.setPlayStatus(PlayStatus.NOT_STANDBY);

        PartyResponseDTO response = mock(PartyResponseDTO.class);

        when(partyRepository.findById(1L))
                .thenReturn(Optional.of(party));
        when(partyRepository.save(party)).thenReturn(party);
        when(partyMapper.toResponseDTO(party)).thenReturn(response);

        PartyResponseDTO result =
                partyService.updatePartyStatus(1L, PlayStatus.NOT_STANDBY);

        assertThat(result).isSameAs(response);
        assertThat(party.getPlayStatus())
                .isEqualTo(PlayStatus.NOT_STANDBY);

        verify(partyRepository).save(party);
    }
}
