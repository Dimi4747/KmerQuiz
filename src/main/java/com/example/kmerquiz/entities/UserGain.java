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

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserGain {
    @EmbeddedId
    private IdUserGain idUserGain;
    @Basic(optional = false)
    private Date gettingDate;

    @ManyToOne
    @MapsId("idUser")
    @JoinColumn(name = "IdUser", referencedColumnName = "IdUser")
    private User user;

    @ManyToOne
    @MapsId("idGain")
    @JoinColumn(name = "IdGain", referencedColumnName = "IdGain")
    private Gain gain;
}