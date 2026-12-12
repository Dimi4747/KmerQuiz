package com.example.kmerquiz.controllers;

import com.example.kmerquiz.dto.ResponseRequestDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.services.Interface.ReponseServiceInt;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResponseController {

    private final ReponseServiceInt responseService;

    @PostMapping("/questions/{idQuestion}/responses")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseResponseDTO save(@PathVariable long idQuestion,
                                    @Valid @RequestBody ResponseRequestDTO dto) {
        return responseService.save(idQuestion, dto);
    }

    @GetMapping("/questions/{idQuestion}/responses")
    public List<ResponseResponseDTO> findAllByQuestion(@PathVariable long idQuestion) {
        return responseService.findAllByQuestion(idQuestion);
    }

    @GetMapping("/responses/{id}")
    public ResponseResponseDTO findById(@PathVariable long id) {
        return responseService.findById(id);
    }

    @PutMapping("/responses/{id}")
    public ResponseResponseDTO update(@PathVariable long id,
                                      @Valid @RequestBody ResponseRequestDTO dto) {
        return responseService.update(id, dto);
    }

    @DeleteMapping("/responses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable long id) {
        responseService.deleteById(id);
    }
}