package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.TypeRessources;

public record RessourceRequestDTO(
         long IdResource,
         String urlRessources,
         String description,
         String extensionRessources,
         TypeRessources typeRessources,
         Long IdQuestion,
         Long IdGain

) {

}
