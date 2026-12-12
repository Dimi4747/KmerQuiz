package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.UserPartyDTO;
import com.example.kmerquiz.services.Interface.UserPartyServiceInt;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/user-parties")
@RequiredArgsConstructor
public class UserPartyController {

    private final UserPartyServiceInt userPartyService;

    @PostMapping("/{idUser}/{codeParty}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or #idUser == authentication.principal.idUser")
    public UserPartyDTO joinParty(@PathVariable("idUser") @P("idUser") String idUser,
                                  @PathVariable Long codeParty) {
        return userPartyService.joinParty(idUser, codeParty);
    }

    @PatchMapping("/{idUser}/{codeParty}/score")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPartyDTO updateScore(@PathVariable String idUser,
                                    @PathVariable Long codeParty,
                                    @RequestParam double score) {
        return userPartyService.updateScore(idUser, codeParty, score);
    }

    @GetMapping("/party/{codeParty}")
    public List<UserPartyDTO> getParticipants(@PathVariable Long codeParty) {
        return userPartyService.getPartyParticipants(codeParty);
    }

    @GetMapping("/party/{codeParty}/leaderboard")
    public List<UserPartyDTO> getLeaderboard(@PathVariable Long codeParty) {
        return userPartyService.getPartyLeaderboard(codeParty);
    }

    @GetMapping("/user/{idUser}")
    @PreAuthorize("hasRole('ADMIN') or #idUser == authentication.principal.idUser")
    public List<UserPartyDTO> getUserParties(
            @PathVariable("idUser") @P("idUser") String idUser) {
        return userPartyService.getUserParties(idUser);
    }

    @DeleteMapping("/{idUser}/{codeParty}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or #idUser == authentication.principal.idUser")
    public void leaveParty(@PathVariable("idUser") @P("idUser") String idUser,
                           @PathVariable Long codeParty) {
        userPartyService.leaveParty(idUser, codeParty);
    }
}