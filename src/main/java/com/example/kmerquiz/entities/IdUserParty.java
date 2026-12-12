package com.example.kmerquiz.entities;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class IdUserParty implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idUser;
    private Long idParty;
}
