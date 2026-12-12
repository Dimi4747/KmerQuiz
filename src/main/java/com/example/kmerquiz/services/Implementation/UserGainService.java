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
import com.example.kmerquiz.services.Interface.UserGainServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class UserGainService implements UserGainServiceInt {

    private final UserGainRepository userGainRepository;
    private final UserRepository userRepository;
    private final GainRepository gainRepository;
    private final UserGainMapper userGainMapper;

    public UserGainService(
            UserGainRepository userGainRepository,
            UserRepository userRepository,
            GainRepository gainRepository,
            UserGainMapper userGainMapper
    ) {
        this.userGainRepository = userGainRepository;
        this.userRepository = userRepository;
        this.gainRepository = gainRepository;
        this.userGainMapper = userGainMapper;
    }

    @Override
    public UserGainDTO awardGainToUser(String idUser, Long idGain) {
        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceNotFoundException("User", "idUser", idUser));

        Gain gain = gainRepository.findById(idGain)
                .orElseThrow(() -> new RessourceNotFoundException("Gain", "idGain", idGain));

        IdUserGain id = new IdUserGain(idUser, idGain);
        if (userGainRepository.existsById(id)) {
            throw new DuplicatedRessourceException("User already received this gain");
        }

        UserGain userGain = new UserGain();
        userGain.setIdUserGain(id);
        userGain.setUser(user);
        userGain.setGain(gain);
        userGain.setGettingDate(new Date());

        UserGain saved = userGainRepository.save(userGain);
        return userGainMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserGainDTO> getGainsByUser(String idUser) {
        if (!userRepository.existsById(idUser)) {
            throw new RessourceNotFoundException("User", "idUser", idUser);
        }
        return userGainMapper.toDTOList(userGainRepository.findAllByIdUserGain_IdUser(idUser));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserGainDTO> getUsersByGain(Long idGain) {
        if (!gainRepository.existsById(idGain)) {
            throw new RessourceNotFoundException("Gain", "idGain", idGain);
        }
        return userGainMapper.toDTOList(userGainRepository.findByIdUserGain_IdGain(idGain));
    }

    @Override
    public void revokeGainFromUser(String idUser, Long idGain) {
        IdUserGain id = new IdUserGain(idUser, idGain);
        if (!userGainRepository.existsById(id)) {
            throw new RessourceNotFoundException("UserGain association not found for user " + idUser + " and gain " + idGain);
        }
        userGainRepository.deleteById(id);
    }
}
