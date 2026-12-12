package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.UserPartyDTO;
import com.example.kmerquiz.entities.IdUserParty;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.entities.UserParty;
import com.example.kmerquiz.mappers.UserPartyMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.repositories.UserRepository;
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
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class UserPartyServiceTest {

    @Mock
    private UserPartyRepository userPartyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PartyRepository partyRepository;

    @Mock
    private UserPartyMapper userPartyMapper;

    @InjectMocks
    private UserPartyService userPartyService;

    @Test
    void joinParty_shouldSaveNewMembershipWithZeroScore() {
        User user = new User();
        Party party = new Party();
        party.setMaxPlayersParty(4);
        UserParty saved = new UserParty();
        UserPartyDTO expected = new UserPartyDTO("user-1", "3", 0.0);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(partyRepository.findById(3L)).thenReturn(Optional.of(party));
        when(userPartyRepository.existsById(new IdUserParty("user-1", 3L))).thenReturn(false);
        when(userPartyRepository.findByIdUserParty_idParty(3L)).thenReturn(List.of());
        when(userPartyRepository.save(any(UserParty.class))).thenReturn(saved);
        when(userPartyMapper.toDTO(saved)).thenReturn(expected);

        assertThat(userPartyService.joinParty("user-1", 3L)).isEqualTo(expected);

        ArgumentCaptor<UserParty> captor = ArgumentCaptor.forClass(UserParty.class);
        verify(userPartyRepository).save(captor.capture());
        UserParty membership = captor.getValue();
        assertThat(membership.getIdUserParty()).isEqualTo(new IdUserParty("user-1", 3L));
        assertThat(membership.getUser()).isSameAs(user);
        assertThat(membership.getParty()).isSameAs(party);
        assertThat(membership.getScorePlayer()).isZero();
    }

    @Test
    void joinParty_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userPartyService.joinParty("missing", 3L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found: idUser=missing");

        verifyNoInteractions(partyRepository, userPartyRepository, userPartyMapper);
    }

    @Test
    void joinParty_shouldThrowWhenPartyDoesNotExist() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(new User()));
        when(partyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userPartyService.joinParty("user-1", 404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Party not found: codeParty=404");

        verifyNoInteractions(userPartyRepository, userPartyMapper);
    }

    @Test
    void joinParty_shouldRejectExistingMembership() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(new User()));
        when(partyRepository.findById(3L)).thenReturn(Optional.of(new Party()));
        when(userPartyRepository.existsById(new IdUserParty("user-1", 3L))).thenReturn(true);

        assertThatThrownBy(() -> userPartyService.joinParty("user-1", 3L))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("User already joined party: 3");

        verify(userPartyRepository, never()).findByIdUserParty_idParty(anyLong());
        verify(userPartyRepository, never()).save(any());
        verifyNoInteractions(userPartyMapper);
    }

    @Test
    void joinParty_shouldRejectPartyAtCapacity() {
        Party party = new Party();
        party.setMaxPlayersParty(1);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(new User()));
        when(partyRepository.findById(3L)).thenReturn(Optional.of(party));
        when(userPartyRepository.existsById(new IdUserParty("user-1", 3L))).thenReturn(false);
        when(userPartyRepository.findByIdUserParty_idParty(3L))
                .thenReturn(List.of(new UserParty()));

        assertThatThrownBy(() -> userPartyService.joinParty("user-1", 3L))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Party is already full (max: 1)");

        verify(userPartyRepository, never()).save(any());
        verifyNoInteractions(userPartyMapper);
    }

    @Test
    void updateScore_shouldUpdateAndReturnMembership() {
        IdUserParty id = new IdUserParty("user-1", 3L);
        UserParty membership = new UserParty();
        membership.setIdUserParty(id);
        UserPartyDTO expected = new UserPartyDTO("user-1", "3", 45.5);
        when(userPartyRepository.findById(id)).thenReturn(Optional.of(membership));
        when(userPartyRepository.save(membership)).thenReturn(membership);
        when(userPartyMapper.toDTO(membership)).thenReturn(expected);

        assertThat(userPartyService.updateScore("user-1", 3L, 45.5)).isEqualTo(expected);
        assertThat(membership.getScorePlayer()).isEqualTo(45.5);
        verify(userPartyRepository).save(membership);
    }

    @Test
    void updateScore_shouldThrowWhenMembershipDoesNotExist() {
        IdUserParty id = new IdUserParty("user-1", 404L);
        when(userPartyRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userPartyService.updateScore("user-1", 404L, 45.5))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("UserParty not found for user user-1 and party 404");

        verify(userPartyRepository, never()).save(any());
        verifyNoInteractions(userPartyMapper);
    }

    @Test
    void getPartyParticipants_shouldMapParticipantsForExistingParty() {
        List<UserParty> memberships = List.of(new UserParty());
        List<UserPartyDTO> expected = List.of(new UserPartyDTO("user-1", "3", 10.0));
        when(partyRepository.existsById(3L)).thenReturn(true);
        when(userPartyRepository.findByIdUserParty_idParty(3L)).thenReturn(memberships);
        when(userPartyMapper.toDTOList(memberships)).thenReturn(expected);

        assertThat(userPartyService.getPartyParticipants(3L)).isEqualTo(expected);

        verify(userPartyMapper).toDTOList(memberships);
    }

    @Test
    void getPartyParticipants_shouldThrowWhenPartyDoesNotExist() {
        when(partyRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> userPartyService.getPartyParticipants(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Party not found: codeParty=404");

        verifyNoInteractions(userPartyRepository, userPartyMapper);
    }

    @Test
    void getPartyLeaderboard_shouldMapOrderedParticipants() {
        List<UserParty> memberships = List.of(new UserParty());
        List<UserPartyDTO> expected = List.of(new UserPartyDTO("user-1", "3", 10.0));
        when(partyRepository.existsById(3L)).thenReturn(true);
        when(userPartyRepository.findByIdUserParty_idPartyOrderByScorePlayerDesc(3L))
                .thenReturn(memberships);
        when(userPartyMapper.toDTOList(memberships)).thenReturn(expected);

        assertThat(userPartyService.getPartyLeaderboard(3L)).isEqualTo(expected);

        verify(userPartyRepository).findByIdUserParty_idPartyOrderByScorePlayerDesc(3L);
        verify(userPartyMapper).toDTOList(memberships);
    }

    @Test
    void getPartyLeaderboard_shouldThrowWhenPartyDoesNotExist() {
        when(partyRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> userPartyService.getPartyLeaderboard(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Party not found: codeParty=404");

        verifyNoInteractions(userPartyRepository, userPartyMapper);
    }

    @Test
    void getUserParties_shouldMapPartiesForExistingUser() {
        List<UserParty> memberships = List.of(new UserParty());
        List<UserPartyDTO> expected = List.of(new UserPartyDTO("user-1", "3", 10.0));
        when(userRepository.existsById("user-1")).thenReturn(true);
        when(userPartyRepository.findByIdUserParty_idUser("user-1")).thenReturn(memberships);
        when(userPartyMapper.toDTOList(memberships)).thenReturn(expected);

        assertThat(userPartyService.getUserParties("user-1")).isEqualTo(expected);

        verify(userPartyMapper).toDTOList(memberships);
    }

    @Test
    void getUserParties_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> userPartyService.getUserParties("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found: idUser=missing");

        verifyNoInteractions(userPartyRepository, userPartyMapper);
    }

    @Test
    void leaveParty_shouldDeleteExistingMembership() {
        IdUserParty id = new IdUserParty("user-1", 3L);
        when(userPartyRepository.existsById(id)).thenReturn(true);

        userPartyService.leaveParty("user-1", 3L);

        verify(userPartyRepository).deleteById(id);
    }

    @Test
    void leaveParty_shouldThrowWhenMembershipDoesNotExist() {
        IdUserParty id = new IdUserParty("user-1", 404L);
        when(userPartyRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> userPartyService.leaveParty("user-1", 404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("UserParty not found for user user-1 and party 404");

        verify(userPartyRepository, never()).deleteById(any());
    }
}
