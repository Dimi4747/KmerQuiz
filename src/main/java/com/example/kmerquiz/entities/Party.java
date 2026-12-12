package com.example.kmerquiz.entities;

import com.example.kmerquiz.utils.PlayStatus;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Party {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codeParty;
    @Basic(optional = false)
    private Date createdParty;
    @Basic(optional = false)
    private int maxPlayersParty;
    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private PlayStatus playStatus;

    @OneToMany(mappedBy = "parties", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Quiz> quizzes;

    @PrePersist
    void onCreate() {
        if (createdParty == null) {
            createdParty = new Date();
        }
    }
}