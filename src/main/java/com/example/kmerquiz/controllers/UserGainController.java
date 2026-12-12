package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.services.Interface.UserGainServiceInt;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/user-gains")
@RequiredArgsConstructor
public class UserGainController {

    private final UserGainServiceInt userGainService;

    @PostMapping("/{idUser}/{idGain}")
    @ResponseStatus(HttpStatus.CREATED)
    public UserGainDTO awardGain(@PathVariable("idUser") String idUser,
                                 @PathVariable Long idGain) {
        return userGainService.awardGainToUser(idUser, idGain);
    }

    @GetMapping("/user/{idUser}")
    @PreAuthorize("hasRole('ADMIN') or #idUser == authentication.principal.idUser")
    public List<UserGainDTO> getGainsByUser(@PathVariable("idUser") @P("idUser") String idUser) {
        return userGainService.getGainsByUser(idUser);
    }

    @GetMapping("/gain/{idGain}")
    public List<UserGainDTO> getUsersByGain(@PathVariable Long idGain) {
        return userGainService.getUsersByGain(idGain);
    }

    @DeleteMapping("/{idUser}/{idGain}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeGain(@PathVariable String idUser, @PathVariable Long idGain) {
        userGainService.revokeGainFromUser(idUser, idGain);
    }
}