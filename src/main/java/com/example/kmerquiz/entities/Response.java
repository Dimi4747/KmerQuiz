package com.example.kmerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Response {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long IdResponse;
    @Basic(optional = false)
    private String labelResponse;
    private boolean isCorrect;

    @ManyToOne
    @JoinColumn(name = "IdQuestion", referencedColumnName = "IdQuestion")
    private Question question;
}
