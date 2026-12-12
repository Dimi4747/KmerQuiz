package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.utils.TypeGain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GainRepository extends JpaRepository<Gain, Long> {
    List<Gain> findByTypeGain(TypeGain typeGain);

    List<Gain> findByScoreMinLessThanEqual(double score);

    java.util.Optional<Gain> findByLabelGainIgnoreCase(String labelGain);

    java.util.List<Gain> findAllByTypeGain(TypeGain typeGain);
}
