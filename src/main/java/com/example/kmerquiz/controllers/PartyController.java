package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.PartyRequestDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.services.Interface.PartyServiceInt;
import com.example.kmerquiz.utils.PlayStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/parties")
@RequiredArgsConstructor
public class PartyController {

    private final PartyServiceInt partyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartyResponseDTO create(@Valid @RequestBody PartyRequestDTO dto) {
        return partyService.createParty(dto);
    }

    @GetMapping
    public List<PartyResponseDTO> getAll(@RequestParam(required = false) PlayStatus status) {
        if (status == null) {
            return partyService.getAllParties();
        }
        return partyService.getPartiesByStatus(status);
    }

    @GetMapping("/{codeParty}")
    public PartyResponseDTO getById(@PathVariable Long codeParty) {
        return partyService.getPartyById(codeParty);
    }

    @PutMapping("/{codeParty}")
    public PartyResponseDTO update(@PathVariable Long codeParty,
                                   @Valid @RequestBody PartyRequestDTO dto) {
        return partyService.updateParty(codeParty, dto);
    }

    @PatchMapping("/{codeParty}/status")
    public PartyResponseDTO updateStatus(@PathVariable Long codeParty,
                                         @RequestParam PlayStatus status) {
        return partyService.updatePartyStatus(codeParty, status);
    }

    @DeleteMapping("/{codeParty}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long codeParty) {
        partyService.deleteParty(codeParty);
    }
}