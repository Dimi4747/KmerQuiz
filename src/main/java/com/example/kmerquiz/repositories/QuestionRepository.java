package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    java.util.List<Question> findAllByCategories_IdCategory(long idCategory);
    java.util.List<Question> findAllByDifficulty_IdDifficulty(long idDifficulty);

    List<Question> findByDifficulty_IdDifficulty(Long idDifficulty);

    List<Question> findByCategories_IdCategory(Long idCategory);
}
