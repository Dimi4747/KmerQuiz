
package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.entities.UserGain;
import com.example.kmerquiz.entities.UserParty;
import com.example.kmerquiz.mappers.UserGainMapper;
import com.example.kmerquiz.mappers.UserMapper;
import com.example.kmerquiz.repositories.UserGainRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.Generator;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    Generator generator;

    @Mock
    UserMapper userMapper;

    @Mock
    UserGainRepository userGainRepository;

    @Mock
    UserPartyRepository userPartyRepository;

    @Mock
    UserGainMapper userGainMapper;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    private UserRequestDTO request() {
        return new UserRequestDTO(
                "Dimitri01",
                "dimitri@gmail.com",
                "699123456",
                "avatar.png",
                "password123",
                RoleUser.ADMIN
        );
    }

    // ---------- createUser ----------

    @Test
    @DisplayName("createUser : crée un utilisateur avec succès")
    void createUser_shouldCreateUserSuccessfully() {
        UserRequestDTO dto = request();
        User user = new User();

        UserResponseDTO response = mock(UserResponseDTO.class);

        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(false);
        when(userRepository.existsByEmailUser("dimitri@gmail.com"))
                .thenReturn(false);
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(generator.generateUserID(RoleUser.PLAYER))
                .thenReturn("PYR2026123456");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(response);

        UserResponseDTO result = userService.createUser(dto);

        assertThat(result).isSameAs(response);

        assertThat(user.getRoleUser()).isEqualTo(RoleUser.PLAYER);
        assertThat(user.getUserStatut()).isEqualTo(UserStatut.ACTIVE);
        assertThat(user.getPasswordUser()).isEqualTo("encodedPassword");
        assertThat(user.getIdUser()).isEqualTo("PYR2026123456");
        assertThat(user.getInscriptionDateUser()).isNotNull();

        verify(userRepository).save(user);
        verify(passwordEncoder).encode("password123");
        verify(generator).generateUserID(RoleUser.PLAYER);
    }

    @Test
    @DisplayName("createUser : refuse un pseudo déjà utilisé")
    void createUser_shouldThrow_whenPseudoAlreadyExists() {
        UserRequestDTO dto = request();

        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("User already exists");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper, passwordEncoder, generator);
    }

    @Test
    @DisplayName("createUser : refuse une adresse email déjà utilisée")
    void createUser_shouldThrow_whenEmailAlreadyExists() {
        UserRequestDTO dto = request();

        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(false);
        when(userRepository.existsByEmailUser("dimitri@gmail.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("User already exists");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userMapper, passwordEncoder, generator);
    }

    @Test
    @DisplayName("createUser : encode le mot de passe avant enregistrement")
    void createUser_shouldEncodePassword() {
        UserRequestDTO dto = request();
        User user = new User();

        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(false);
        when(userRepository.existsByEmailUser("dimitri@gmail.com"))
                .thenReturn(false);
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");
        when(generator.generateUserID(RoleUser.PLAYER))
                .thenReturn("PYR2026123456");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user))
                .thenReturn(mock(UserResponseDTO.class));

        userService.createUser(dto);

        assertThat(user.getPasswordUser()).isEqualTo("hashedPassword");
    }

    @Test
    @DisplayName("createUser : attribue toujours le rôle PLAYER et le statut ACTIVE")
    void createUser_shouldSetDefaultRoleAndStatus() {
        UserRequestDTO dto = request();
        User user = new User();

        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(false);
        when(userRepository.existsByEmailUser("dimitri@gmail.com"))
                .thenReturn(false);
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(generator.generateUserID(RoleUser.PLAYER))
                .thenReturn("PYR2026123456");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user))
                .thenReturn(mock(UserResponseDTO.class));

        userService.createUser(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertThat(savedUser.getRoleUser()).isEqualTo(RoleUser.PLAYER);
        assertThat(savedUser.getUserStatut()).isEqualTo(UserStatut.ACTIVE);
    }

    @Test
    void createUser_shouldSkipEmailLookupWhenEmailIsNull() {
        UserRequestDTO dto = new UserRequestDTO(
                "Dimitri01", null, "699123456", "avatar.png", "password123", RoleUser.ADMIN);
        User user = new User();
        when(userRepository.existsByPseudoUserIgnoreCase("Dimitri01")).thenReturn(false);
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(generator.generateUserID(RoleUser.PLAYER)).thenReturn("PYR2026123456");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(mock(UserResponseDTO.class));

        userService.createUser(dto);

        verify(userRepository, never()).existsByEmailUser(anyString());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserById_shouldUpdateProfileAndPreserveSystemFields() {
        UserRequestDTO dto = request();
        User user = new User();
        user.setIdUser("PYR2026123456");
        user.setPseudoUser("Dimitri01");
        user.setEmailUser("dimitri@gmail.com");
        user.setPhoneUser("699000000");
        user.setAvatarUser("old.png");
        user.setPasswordUser("oldPassword");
        user.setRoleUser(RoleUser.ADMIN);
        user.setUserStatut(UserStatut.BLOCKED);
        user.setGlobalScore(80);
        Date inscriptionDate = new Date(1000L);
        user.setInscriptionDateUser(inscriptionDate);
        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        UserResponseDTO expected = mock(UserResponseDTO.class);
        when(userMapper.toDTO(user)).thenReturn(expected);

        assertThat(userService.updateUser("PYR2026123456", dto)).isSameAs(expected);

        assertThat(user.getPseudoUser()).isEqualTo("Dimitri01");
        assertThat(user.getEmailUser()).isEqualTo("dimitri@gmail.com");
        assertThat(user.getPhoneUser()).isEqualTo("699123456");
        assertThat(user.getAvatarUser()).isEqualTo("avatar.png");
        assertThat(user.getPasswordUser()).isEqualTo("encodedPassword");
        assertThat(user.getRoleUser()).isEqualTo(RoleUser.ADMIN);
        assertThat(user.getUserStatut()).isEqualTo(UserStatut.BLOCKED);
        assertThat(user.getGlobalScore()).isEqualTo(80);
        assertThat(user.getInscriptionDateUser()).isSameAs(inscriptionDate);
        verify(userRepository).save(user);
    }

    @Test
    void updateUserById_shouldRejectPseudoOwnedByAnotherUser() {
        User user = new User();
        user.setIdUser("user-1");
        User other = new User();
        other.setIdUser("user-2");
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> userService.updateUser("user-1", request()))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Pseudo already used");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, userMapper);
    }

    @Test
    void updateUserById_shouldRejectEmailOwnedByAnotherUser() {
        User user = new User();
        user.setIdUser("user-1");
        user.setPseudoUser("OldPseudo");
        user.setEmailUser("old@example.com");
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01")).thenReturn(Optional.empty());
        when(userRepository.existsByEmailUser("dimitri@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser("user-1", request()))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("Email already used");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, userMapper);
    }

    @Test
    void updateUserById_shouldAllowKeepingOwnEmail() {
        User user = new User();
        user.setIdUser("user-1");
        user.setEmailUser("dimitri@gmail.com");
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(mock(UserResponseDTO.class));

        userService.updateUser("user-1", request());

        verify(userRepository, never()).existsByEmailUser(anyString());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserById_shouldAllowAnUnclaimedEmail() {
        User user = new User();
        user.setIdUser("user-1");
        user.setEmailUser("old@example.com");
        UserRequestDTO dto = new UserRequestDTO(
                "NewPseudo", "new@example.com", "699123456",
                "avatar.png", "password123", RoleUser.PLAYER);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("NewPseudo")).thenReturn(Optional.empty());
        when(userRepository.existsByEmailUser("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(mock(UserResponseDTO.class));

        userService.updateUser("user-1", dto);

        assertThat(user.getEmailUser()).isEqualTo("new@example.com");
        verify(userRepository).existsByEmailUser("new@example.com");
    }

    @Test
    void updateUserById_shouldAllowNullEmail() {
        User user = new User();
        user.setIdUser("user-1");
        UserRequestDTO dto = new UserRequestDTO(
                "NewPseudo", null, "699123456",
                "avatar.png", "password123", RoleUser.PLAYER);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userRepository.findByPseudoUserIgnoreCase("NewPseudo")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDTO(user)).thenReturn(mock(UserResponseDTO.class));

        userService.updateUser("user-1", dto);

        assertThat(user.getEmailUser()).isNull();
        verify(userRepository, never()).existsByEmailUser(anyString());
    }

    @Test
    void updateUserById_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser("missing", request()))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, userMapper);
    }

    @Test
    void updateUserByPseudo_shouldApplyUpdateToFoundUser() {
        User user = new User();
        user.setIdUser("PYR2026123456");
        user.setEmailUser("dimitri@gmail.com");
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01"))
                .thenReturn(Optional.of(user));
        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        UserResponseDTO expected = mock(UserResponseDTO.class);
        when(userMapper.toDTO(user)).thenReturn(expected);

        assertThat(userService.updateUser(request())).isSameAs(expected);

        assertThat(user.getPhoneUser()).isEqualTo("699123456");
        assertThat(user.getAvatarUser()).isEqualTo("avatar.png");
        assertThat(user.getPasswordUser()).isEqualTo("encodedPassword");
        verify(userRepository).save(user);
    }

    @Test
    void updateUserByPseudo_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByPseudoUserIgnoreCase("Dimitri01")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(request()))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, never()).save(any());
    }

    @Test
    void findUserById_shouldMapFoundUser() {
        User user = new User();
        UserResponseDTO expected = mock(UserResponseDTO.class);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(userMapper.toDTO(user)).thenReturn(expected);

        assertThat(userService.findUserById("user-1")).isSameAs(expected);
    }

    @Test
    void findUserById_shouldThrowWhenMissing() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserById("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verifyNoInteractions(userMapper);
    }

    @Test
    void findAllUsers_shouldMapAllUsers() {
        List<User> users = List.of(new User());
        List<UserResponseDTO> expected = List.of(mock(UserResponseDTO.class));
        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toDTOList(users)).thenReturn(expected);

        assertThat(userService.findAllUsers()).isEqualTo(expected);

        verify(userMapper).toDTOList(users);
    }

    @Test
    void findAllUsersByUserToken_shouldSearchAndMapUsers() {
        List<User> users = List.of(new User());
        List<UserResponseDTO> expected = List.of(mock(UserResponseDTO.class));
        when(userRepository.findAllByPseudoUserContainingIgnoreCaseOrEmailUserContainingIgnoreCase(
                "search", "search")).thenReturn(users);
        when(userMapper.toDTOList(users)).thenReturn(expected);

        assertThat(userService.findAllUsersByUserToken("search")).isEqualTo(expected);

        verify(userRepository).findAllByPseudoUserContainingIgnoreCaseOrEmailUserContainingIgnoreCase(
                "search", "search");
        verify(userMapper).toDTOList(users);
    }

    @Test
    void deleteUserById_shouldDeleteExistingUser() {
        when(userRepository.existsById("user-1")).thenReturn(true);

        userService.deleteUserById("user-1");

        verify(userRepository).deleteById("user-1");
    }

    @Test
    void deleteUserById_shouldThrowWhenMissing() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUserById("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verify(userRepository, never()).deleteById(anyString());
    }

    @Test
    void calculateUserScore_shouldReturnStoredScore() {
        User user = new User();
        user.setGlobalScore(135);
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

        assertThat(userService.calculateUserScore("user-1")).isEqualTo(135);
    }

    @Test
    void calculateUserScore_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.calculateUserScore("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void getGainHistory_shouldMapHistoryForExistingUser() {
        List<UserGain> gains = List.of(new UserGain());
        List<UserGainDTO> expected = List.of(new UserGainDTO("user-1", 2L, new Date()));
        when(userRepository.existsById("user-1")).thenReturn(true);
        when(userGainRepository.findAllByIdUserGain_IdUser("user-1")).thenReturn(gains);
        when(userGainMapper.toDTOList(gains)).thenReturn(expected);

        assertThat(userService.getGainHistory("user-1")).isEqualTo(expected);

        verify(userGainMapper).toDTOList(gains);
    }

    @Test
    void getGainHistory_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> userService.getGainHistory("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verifyNoInteractions(userGainRepository, userGainMapper);
    }

    @Test
    void getAllParty_shouldMapMembershipsToPartyResponses() {
        Date created = new Date(1000L);
        Party party = new Party();
        party.setCodeParty(7L);
        party.setCreatedParty(created);
        party.setMaxPlayersParty(4);
        party.setPlayStatus(PlayStatus.IN_PROGRESS);
        UserParty membership = new UserParty();
        membership.setParty(party);
        when(userRepository.existsById("user-1")).thenReturn(true);
        when(userPartyRepository.findAllByIdUserParty_idUser("user-1"))
                .thenReturn(List.of(membership));

        assertThat(userService.getAllParty("user-1"))
                .containsExactly(new PartyResponseDTO("7", created, 4, PlayStatus.IN_PROGRESS));
    }

    @Test
    void getAllParty_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> userService.getAllParty("missing"))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");

        verifyNoInteractions(userPartyRepository);
    }
}
