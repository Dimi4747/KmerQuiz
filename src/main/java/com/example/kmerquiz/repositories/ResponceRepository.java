package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Response;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResponceRepository extends JpaRepository<Response, Long> {
    java.util.List<Response> findAllByQuestion_IdQuestion(long idQuestion);

    java.util.List<Response> findByQuestion_IdQuestion(long idQuestion);
}
