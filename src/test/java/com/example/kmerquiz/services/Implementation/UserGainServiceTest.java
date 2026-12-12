package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.entities.IdUserGain;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.entities.UserGain;
import com.example.kmerquiz.mappers.UserGainMapper;
import com.example.kmerquiz.repositories.GainRepository;
import com.example.kmerquiz.repositories.UserGainRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class UserGainServiceTest {

    @Mock
    private UserGainRepository userGainRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GainRepository gainRepository;

    @Mock
    private UserGainMapper userGainMapper;

    @InjectMocks
    private UserGainService userGainService;

    @Test
    void awardGainToUser_shouldSaveAssociationWithCurrentDate() {
        User user = new User();
        Gain gain = new Gain();
        UserGain saved = new UserGain();
        UserGainDTO expected = new UserGainDTO("user-1", 6L, new Date());
        IdUserGain id = new IdUserGain("user-1", 6L);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(gainRepository.findById(6L)).thenReturn(Optional.of(gain));
        when(userGainRepository.existsById(id)).thenReturn(false);
        when(userGainRepository.save(any(UserGain.class))).thenReturn(saved);
        when(userGainMapper.toDTO(saved)).thenReturn(expected);
        assertThat(userGainService.awardGainToUser("user-1", 6L)).isEqualTo(expected);

        ArgumentCaptor<UserGain> captor = ArgumentCaptor.forClass(UserGain.class);
        verify(userGainRepository).save(captor.capture());
        UserGain association = captor.getValue();
        assertThat(association.getIdUserGain()).isEqualTo(id);
        assertThat(association.getUser()).isSameAs(user);
        assertThat(association.getGain()).isSameAs(gain);
        assertThat(Math.abs(association.getGettingDate().getTime() - System.currentTimeMillis()))
                .isLessThan(2_000L);
    }

    @Test
    void awardGainToUser_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userGainService.awardGainToUser("missing", 6L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found: idUser=missing");

        verifyNoInteractions(gainRepository, userGainRepository, userGainMapper);
    }

    @Test
    void awardGainToUser_shouldThrowWhenGainDoesNotExist() {
        when(userRepository.findById("user-1")).thenReturn(Optional.of(new User()));
        when(gainRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userGainService.awardGainToUser("user-1", 404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verifyNoInteractions(userGainRepository, userGainMapper);
    }

    @Test
    void awardGainToUser_shouldRejectDuplicateAssociation() {
        IdUserGain id = new IdUserGain("user-1", 6L);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(new User()));
        when(gainRepository.findById(6L)).thenReturn(Optional.of(new Gain()));
        when(userGainRepository.existsById(id)).thenReturn(true);

        assertThatThrownBy(() -> userGainService.awardGainToUser("user-1", 6L))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("User already received this gain");

        verify(userGainRepository, never()).save(any());
        verifyNoInteractions(userGainMapper);
    }

    @Test
    void getGainsByUser_shouldMapGainsForExistingUser() {
        List<UserGain> associations = List.of(new UserGain());
        List<UserGainDTO> expected = List.of(new UserGainDTO("user-1", 6L, new Date()));
        when(userRepository.existsById("user-1")).thenReturn(true);
        when(userGainRepository.findAllByIdUserGain_IdUser("user-1")).thenReturn(associations);
        when(userGainMapper.toDTOList(associations)).thenReturn(expected);

        assertThat(userGainService.getGainsByUser("user-1")).isEqualTo(expected);

        verify(userGainMapper).toDTOList(associations);
    }

    @Test
    void getGainsByUser_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> userGainService.getGainsByUser("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found: idUser=missing");

        verifyNoInteractions(userGainRepository, userGainMapper);
    }

    @Test
    void getUsersByGain_shouldMapUsersForExistingGain() {
        List<UserGain> associations = List.of(new UserGain());
        List<UserGainDTO> expected = List.of(new UserGainDTO("user-1", 6L, new Date()));
        when(gainRepository.existsById(6L)).thenReturn(true);
        when(userGainRepository.findByIdUserGain_IdGain(6L)).thenReturn(associations);
        when(userGainMapper.toDTOList(associations)).thenReturn(expected);

        assertThat(userGainService.getUsersByGain(6L)).isEqualTo(expected);

        verify(userGainMapper).toDTOList(associations);
    }

    @Test
    void getUsersByGain_shouldThrowWhenGainDoesNotExist() {
        when(gainRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> userGainService.getUsersByGain(404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Gain not found: idGain=404");

        verifyNoInteractions(userGainRepository, userGainMapper);
    }

    @Test
    void revokeGainFromUser_shouldDeleteExistingAssociation() {
        IdUserGain id = new IdUserGain("user-1", 6L);
        when(userGainRepository.existsById(id)).thenReturn(true);

        userGainService.revokeGainFromUser("user-1", 6L);

        verify(userGainRepository).deleteById(id);
    }

    @Test
    void revokeGainFromUser_shouldThrowWhenAssociationDoesNotExist() {
        IdUserGain id = new IdUserGain("user-1", 404L);
        when(userGainRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> userGainService.revokeGainFromUser("user-1", 404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("UserGain association not found for user user-1 and gain 404");

        verify(userGainRepository, never()).deleteById(any());
    }
}
