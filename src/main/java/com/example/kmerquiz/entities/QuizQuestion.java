package com.example.kmerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuizQuestion {
    @EmbeddedId
    private IdQuizQuestion idQuizQuestion;
    @Basic(optional = false)
    private boolean status;

    @ManyToOne
    @JoinColumn(name = "IdQuestion", referencedColumnName = "IdQuestion", insertable = false, updatable = false)
    private Question question;

    @ManyToOne
    @JoinColumn(name = "IdQuiz", referencedColumnName = "IdQuiz", insertable = false, updatable = false)
    private Quiz quiz;
}
