package com.example.kmerquiz.entities;

import com.example.kmerquiz.utils.TypeGain;
import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.List;
@Data
@AllArgsConstructor
@Entity
@NoArgsConstructor
public class Gain {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idGain;
    @Basic(optional = false)
    private double scoreMin;
    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private TypeGain typeGain;
    @Basic(optional = false)
    private String labelGain;

    @OneToMany(mappedBy = "gain")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Resources> resources;
}