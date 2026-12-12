package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Resources;
import com.example.kmerquiz.utils.TypeRessources;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RessourceRepository extends JpaRepository<Resources, Long> {
    List<Resources> findAllByGain_IdGain(long idGain);

    List<Resources> findByTypeRessources(TypeRessources typeRessources);

    List<Resources> findByQuestion_IdQuestion(Long idQuestion);

    List<Resources> findByGain_IdGain(Long idGain);
}
