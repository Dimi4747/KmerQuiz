package com.example.kmerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.example.kmerquiz.utils.PlayStatus;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    private  long IdQuiz;
    @Basic(optional = false)
    private  String titleQuiz;
    private String descriptionQuiz;
    @Basic(optional = false)
    private  int durationQuiz;
    @Basic(optional = false)
    private int nbrQuestion;
    @Basic(optional = false)
    private double totalScore;
    private double scoreMinQuiz;
    @Basic(optional = false)
    private Date beginDateQuiz;
    private Date endDateQuiz;
    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private PlayStatus statusQuiz;
    private Boolean isValidatedquiz;


    @ManyToOne()
    @JoinColumn(name = "IdUser", referencedColumnName = "IdUser")
    private User user;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuizQuestion> quizQuestions;

    @ManyToOne
    @JoinColumn(name = "CodeParty", referencedColumnName = "CodeParty")
    private Party parties;


}
