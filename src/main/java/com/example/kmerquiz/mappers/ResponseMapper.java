package com.example.kmerquiz.mappers;

import com.example.kmerquiz.dto.ResponseRequestDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.entities.Response;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResponseMapper {

    @Mapping(target = "IdResponse", source = "idResponse")
    @Mapping(target = "isCorrect", source = "correct")
    ResponseResponseDTO toDTO(Response response);

    @Mapping(target = "idResponse", ignore = true)
    @Mapping(target = "correct", source = "isCorrect")
    @Mapping(target = "question", ignore = true)
    Response toEntity(ResponseRequestDTO responseRequestDTO);

    List<Response> toEntityList(List<ResponseRequestDTO> responses);

    List<ResponseResponseDTO> toResponseDTOList(List<Response> responses);
}
