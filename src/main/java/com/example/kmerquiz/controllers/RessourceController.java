package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.RessourceRequestDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.services.Interface.RessourceServiceInt;
import com.example.kmerquiz.utils.TypeRessources;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/ressources")
@RequiredArgsConstructor
public class RessourceController {

    private final RessourceServiceInt ressourceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RessourceResponseDTO create(@Valid @RequestBody RessourceRequestDTO dto) {
        return ressourceService.createRessource(dto);
    }

    @GetMapping
    public List<RessourceResponseDTO> getAll(@RequestParam(required = false) TypeRessources type,
                                             @RequestParam(required = false) Long questionId,
                                             @RequestParam(required = false) Long gainId) {
        if (type != null) {
            return ressourceService.getRessourcesByType(type);
        }
        if (questionId != null) {
            return ressourceService.getRessourcesByQuestion(questionId);
        }
        if (gainId != null) {
            return ressourceService.getRessourcesByGain(gainId);
        }
        return ressourceService.getAllRessources();
    }

    @GetMapping("/{id}")
    public RessourceResponseDTO getById(@PathVariable Long id) {
        return ressourceService.getRessourceById(id);
    }

    @PutMapping("/{id}")
    public RessourceResponseDTO update(@PathVariable Long id,
                                       @Valid @RequestBody RessourceRequestDTO dto) {
        return ressourceService.updateRessource(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ressourceService.deleteRessource(id);
    }
}