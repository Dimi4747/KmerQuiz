package com.example.kmerquiz.entities;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdQuizQuestion implements Serializable {
    private static final long serialVersionUID = 1L;
    private long idQuiz;
    private long idQuestion;
}