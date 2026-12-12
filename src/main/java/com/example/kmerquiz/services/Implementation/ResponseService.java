package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.ResponseRequestDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.mappers.ResponseMapper;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.ResponceRepository;
import com.example.kmerquiz.services.Interface.ReponseServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResponseService implements ReponseServiceInt {
    private final ResponceRepository responseRepository;
    private final QuestionRepository questionRepository;
    private final ResponseMapper responseMapper;

    @Override
    public ResponseResponseDTO save(long IdQuestion, ResponseRequestDTO responseRequestDTO) {
        var question = questionRepository.findById(IdQuestion)
                .orElseThrow(() -> new RessourceNotFoundException("Question not found"));
        var response = responseMapper.toEntity(responseRequestDTO);
        response.setQuestion(question);
        return responseMapper.toDTO(responseRepository.save(response));
    }

    @Override
    public ResponseResponseDTO update(long IdResponse, ResponseRequestDTO responseRequestDTO) {
        var response = responseRepository.findById(IdResponse)
                .orElseThrow(() -> new RessourceNotFoundException("Response not found"));
        response.setLabelResponse(responseRequestDTO.labelResponse());
        response.setCorrect(responseRequestDTO.isCorrect());
        return responseMapper.toDTO(responseRepository.save(response));
    }

    @Override
    public ResponseResponseDTO findById(long IdResponse) {
        return responseRepository.findById(IdResponse)
                .map(responseMapper::toDTO)
                .orElseThrow(() -> new RessourceNotFoundException("Response not found"));
    }

    @Override
    public List<ResponseResponseDTO> findAllByQuestion(long IdQuestion) {
        if (!questionRepository.existsById(IdQuestion)) {
            throw new RessourceNotFoundException("Question not found");
        }
        return responseMapper.toResponseDTOList(responseRepository.findAllByQuestion_IdQuestion(IdQuestion));
    }

    @Override
    public void deleteById(long IdResponse) {
        if (!responseRepository.existsById(IdResponse)) {
            throw new RessourceNotFoundException("Response not found");
        }
        responseRepository.deleteById(IdResponse);
    }
}
