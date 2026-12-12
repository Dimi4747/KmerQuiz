package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.utils.PlayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartyRepository extends JpaRepository<Party, Long> {
    List<Party> findByPlayStatus(PlayStatus status);
}
