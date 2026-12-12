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
import com.example.kmerquiz.utils.TypeRessources;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Resources {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long IdResource;
    @Basic(optional = false)
    private String urlRessources;
    private String description;
    @Basic(optional = false)
    private String extensionRessources;
    @Basic(optional = false)
    private TypeRessources typeRessources;

    @ManyToOne
    @JoinColumn(name = "IdQuestion", referencedColumnName = "IdQuestion")
    private Question question;

    @ManyToOne
    @JoinColumn(name = "idGain", referencedColumnName = "idGain")
    private Gain gain;

}
