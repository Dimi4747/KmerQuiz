package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DifficultyRepository extends JpaRepository<Difficulty, Long> {
    public List<Difficulty> findAllByLabelDifficultyContainingIgnoreCase(String labelDifficulty);
    public Optional<Difficulty> findByLabelDifficultyIgnoreCase(String labelDifficulty);
    boolean existsByLabelDifficultyIgnoreCase(String labelDifficulty);
    boolean existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot(String labelDifficulty, Long idDifficulty);

    boolean existsBylabelDifficultyIgnoreCaseAndIdDifficultyNot(@NotBlank @Size(min = 6) String s, Long difficultyDTO);
}
