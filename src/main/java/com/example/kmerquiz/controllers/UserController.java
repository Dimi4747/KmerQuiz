package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.services.Interface.UserServiceInt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserServiceInt userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@Valid @RequestBody UserRequestDTO dto) {
        return userService.createUser(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDTO> getAll(@RequestParam(required = false) String search) {
        if (search == null || search.isBlank()) {
            return userService.findAllUsers();
        }
        return userService.findAllUsersByUserToken(search);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.idUser")
    public UserResponseDTO getById(@PathVariable("id") @P("id") String id) {
        return userService.findUserById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.idUser")
    public UserResponseDTO update(@PathVariable("id") @P("id") String id,
                                  @Valid @RequestBody UserRequestDTO dto) {
        return userService.updateUser(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        userService.deleteUserById(id);
    }

    @GetMapping("/{id}/score")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.idUser")
    public int getScore(@PathVariable("id") @P("id") String id) {
        return userService.calculateUserScore(id);
    }

    @GetMapping("/{id}/gains")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.idUser")
    public List<UserGainDTO> getGainHistory(@PathVariable("id") @P("id") String id) {
        return userService.getGainHistory(id);
    }

    @GetMapping("/{id}/parties")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.idUser")
    public List<PartyResponseDTO> getParties(@PathVariable("id") @P("id") String id) {
        return userService.getAllParty(id);
    }
}