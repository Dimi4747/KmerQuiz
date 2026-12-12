package com.example.kmerquiz.entities;

import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;
import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "users")
public class User {
    @Id
    private String idUser;
    @Basic(optional = false)
    @Column(length = 50, unique = true)
    private String pseudoUser;
    @Column(unique = true)
    private String emailUser;
    @Basic(optional = false)
    private String phoneUser;
    private String avatarUser;
    @Basic(optional = false)
    private String passwordUser;
    @Basic(optional = false)
    private Date inscriptionDateUser;
    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private RoleUser roleUser;
    private int globalScore;
    @Enumerated(EnumType.STRING)
    private UserStatut userStatut;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Quiz> quizList;
}