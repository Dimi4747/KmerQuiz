package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.IdQuizQuestion;
import com.example.kmerquiz.entities.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, IdQuizQuestion> {
    List<QuizQuestion> findByIdQuizQuestion_IdQuiz(Long idQuiz);

    List<QuizQuestion> findByIdQuizQuestion_IdQuestion(Long idQuestion);
}
