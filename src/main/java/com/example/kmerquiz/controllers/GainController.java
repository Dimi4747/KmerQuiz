package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.services.Interface.GainServiceInt;
import com.example.kmerquiz.utils.TypeGain;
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
@RequestMapping("/api/gains")
@RequiredArgsConstructor
public class GainController {

    private final GainServiceInt gainService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GainDTO create(@Valid @RequestBody GainDTO dto) {
        return gainService.createGain(dto);
    }

    @GetMapping
    public List<GainDTO> getAll(@RequestParam(required = false) TypeGain type) {
        if (type == null) {
            return gainService.getAllGains();
        }
        return gainService.getGainsByType(type);
    }

    @GetMapping("/{id}")
    public GainDTO getById(@PathVariable Long id) {
        return gainService.getGainById(id);
    }

    @GetMapping("/eligible")
    public List<GainDTO> getEligibleForScore(@RequestParam double score) {
        return gainService.getGainsEligibleForScore(score);
    }

    @PutMapping("/{id}")
    public GainDTO update(@PathVariable Long id, @Valid @RequestBody GainDTO dto) {
        return gainService.updateGain(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        gainService.deleteGain(id);
    }
}