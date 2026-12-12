package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.kmerquiz.utils.TypeGain;

import java.util.Date;
import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findAllByEndDateQuiz(Date endDate);
    List<Quiz> findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(TypeGain typeGain);
}
