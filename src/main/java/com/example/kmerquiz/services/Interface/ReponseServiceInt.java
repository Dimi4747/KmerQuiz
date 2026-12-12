package com.example.kmerquiz.services.Interface;

import com.example.kmerquiz.dto.ResponseRequestDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;

import java.util.List;

public interface ReponseServiceInt {
    ResponseResponseDTO save(long IdQuestion, ResponseRequestDTO responseRequestDTO);
    ResponseResponseDTO update(long IdResponse, ResponseRequestDTO responseRequestDTO);
    ResponseResponseDTO findById(long IdResponse);
    List<ResponseResponseDTO> findAllByQuestion(long IdQuestion);
    void deleteById(long IdResponse);
}
