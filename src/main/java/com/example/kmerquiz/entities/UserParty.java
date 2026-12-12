package com.example.kmerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserParty {
    @EmbeddedId
    private IdUserParty idUserParty;
    @Basic(optional = false)
    private double scorePlayer;

    @ManyToOne
    @MapsId("idUser")
    @JoinColumn(name = "IdUser", referencedColumnName = "IdUser")
    private User user;

    @ManyToOne
    @MapsId("idParty")
    @JoinColumn(name = "CodeParty", referencedColumnName = "CodeParty")
    private Party party;
}
