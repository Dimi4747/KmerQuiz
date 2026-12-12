package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.mappers.UserGainMapper;
import com.example.kmerquiz.mappers.UserMapper;
import com.example.kmerquiz.repositories.UserGainRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.Interface.UserServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.Generator;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserServiceInt {

    private final UserRepository userRepository;
    private final Generator generator;
    private final UserMapper userMapper;
    private final UserGainRepository userGainRepository;
    private final UserPartyRepository userPartyRepository;
    private final UserGainMapper userGainMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepository.existsByPseudoUserIgnoreCase(dto.pseudoUser())
                || (dto.emailUser() != null && userRepository.existsByEmailUser(dto.emailUser()))) {
            throw new DuplicatedRessourceException("User already exists");
        }
        User user = userMapper.toEntity(dto);
        user.setRoleUser(RoleUser.PLAYER);
        user.setUserStatut(UserStatut.ACTIVE);
        user.setInscriptionDateUser(new Date());
        user.setPasswordUser(passwordEncoder.encode(dto.passwordUser()));
        user.setIdUser(generator.generateUserID(user.getRoleUser()));

        User saved = userRepository.save(user);
        UserResponseDTO response = userMapper.toDTO(saved);

        log.info("Utilisateur créé avec succès : idUser={}, role={}, pseudo={}",
                saved.getIdUser(), saved.getRoleUser(), saved.getPseudoUser());

        return response;
    }

    @Override
    public UserResponseDTO updateUser(UserRequestDTO dto) {
        User user = userRepository.findByPseudoUserIgnoreCase(dto.pseudoUser())
                .orElseThrow(() -> new RessourceNotFoundException("User not found"));
        return updateUser(user.getIdUser(), dto);
    }

    @Override
    public UserResponseDTO updateUser(String idUser, UserRequestDTO dto) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceNotFoundException("User not found"));

        // Le nouveau pseudo ne doit pas appartenir à un autre utilisateur
        userRepository.findByPseudoUserIgnoreCase(dto.pseudoUser())
                .filter(other -> !other.getIdUser().equals(idUser))
                .ifPresent(other -> {
                    throw new DuplicatedRessourceException("Pseudo already used");
                });

        if (dto.emailUser() != null
                && !dto.emailUser().equalsIgnoreCase(user.getEmailUser())
                && userRepository.existsByEmailUser(dto.emailUser())) {
            throw new DuplicatedRessourceException("Email already used");
        }

        // On modifie l'utilisateur existant : rôle, statut, score et date restent intacts
        user.setPseudoUser(dto.pseudoUser());
        user.setEmailUser(dto.emailUser());
        user.setPhoneUser(dto.phoneUser());
        user.setAvatarUser(dto.avatarUser());
        user.setPasswordUser(passwordEncoder.encode(dto.passwordUser()));
        return userMapper.toDTO(userRepository.save(user));
    }

    @Override
    public UserResponseDTO findUserById(String idUser) {
        return userRepository.findById(idUser)
                .map(userMapper::toDTO)
                .orElseThrow(() -> new RessourceNotFoundException("User not found"));
    }

    @Override
    public List<UserResponseDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    @Override
    public List<UserResponseDTO> findAllUsersByUserToken(String token) {
        return userMapper.toDTOList(userRepository
                .findAllByPseudoUserContainingIgnoreCaseOrEmailUserContainingIgnoreCase(token, token));
    }

    @Override
    public void deleteUserById(String idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RessourceNotFoundException("User not found");
        }

        userRepository.deleteById(idUser);

        log.info("Utilisateur supprimé avec succès : idUser={}, décision=suppression", idUser);
    }

    @Override
    public int calculateUserScore(String idUser) {
        return userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceNotFoundException("User not found"))
                .getGlobalScore();
    }

    @Override
    public List<UserGainDTO> getGainHistory(String idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RessourceNotFoundException("User not found");
        }
        return userGainMapper.toDTOList(userGainRepository.findAllByIdUserGain_IdUser(idUser));
    }

    @Override
    public List<PartyResponseDTO> getAllParty(String idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RessourceNotFoundException("User not found");
        }
        return userPartyRepository.findAllByIdUserParty_idUser(idUser).stream()
                .map(userParty -> new PartyResponseDTO(
                        String.valueOf(userParty.getParty().getCodeParty()),
                        userParty.getParty().getCreatedParty(),
                        userParty.getParty().getMaxPlayersParty(),
                        userParty.getParty().getPlayStatus()))
                .toList();
    }
}