package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.mappers.DifficultyMapper;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.repositories.DifficultyRepository;
import com.example.kmerquiz.services.Interface.DifficultyServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DifficultyService implements DifficultyServiceInt {
    private final DifficultyRepository difficultyRepository;
    private final DifficultyMapper difficultyMapper;
    private final QuestionMapper questionMapper;

    @Override
    public DifficultyDTO save(DifficultyDTO difficultyDTO) {
        if (difficultyRepository.existsByLabelDifficultyIgnoreCase(difficultyDTO.labelDifficulty())) {
            throw new DuplicatedRessourceException("Difficulty already exists");
        }
        Difficulty difficulty = difficultyMapper.toEntity(difficultyDTO);
        difficulty.setIdDifficulty(null);
        Difficulty result = difficultyRepository.save(difficulty);
        return difficultyMapper.toDTO(result);
    }
    @Override
    public DifficultyDTO getDifficultyById(long IdDifficulty) {
        Difficulty difficulty = difficultyRepository.findById(IdDifficulty)
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty not found"));
        return difficultyMapper.toDTO(difficulty);
    }

    @Override
    public DifficultyDTO update(DifficultyDTO difficultyDTO) {
        Difficulty difficulty = difficultyRepository.findById(difficultyDTO.IdDifficulty())
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty not found"));
        if (difficultyRepository.existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot(
                difficultyDTO.labelDifficulty(), difficultyDTO.IdDifficulty())) {
            throw new DuplicatedRessourceException("Difficulty already exists");

        }
        difficulty.setLabelDifficulty(difficultyDTO.labelDifficulty());
        Difficulty result = difficultyRepository.save(difficulty);
        return difficultyMapper.toDTO(result);
    }

    @Override
    public List<DifficultyDTO> getByLabelDifficulty(String labelDifficulty) {
        return difficultyMapper.toDTOList(difficultyRepository.findAllByLabelDifficultyContainingIgnoreCase(labelDifficulty));
    }

    @Override
    @Transactional
    public void deleteByLabelDifficulty(String labelDifficulty) {
        Difficulty difficulty = difficultyRepository.findByLabelDifficultyIgnoreCase(labelDifficulty)
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty not found"));
        difficultyRepository.delete(difficulty);

    }

    @Override
    public void deleteById(long IdDifficulty) {
        Difficulty difficulty = difficultyRepository.findById(IdDifficulty)
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty not found"));
        difficultyRepository.delete(difficulty);
    }

    @Override
    @Transactional
    public List<QuestionResponseDTO> findAllQuestions(long IdDifficulty) {
        Difficulty difficulty = difficultyRepository.findById(IdDifficulty)
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty not found"));
        return difficulty.getQuestions() == null ? List.of() : questionMapper.toDTOList(difficulty.getQuestions());
    }

    @Override
    public DifficultyDTO create(DifficultyDTO dto) {
        return save(dto);
    }

    @Override
    public List<DifficultyDTO> getAll() {
        return difficultyMapper.toDTOList(difficultyRepository.findAll());
    }

    @Override
    public DifficultyDTO getById(Long id) {
        return getDifficultyById(id);
    }

    @Override
    public DifficultyDTO update(Long id, DifficultyDTO dto) {
        return update(new DifficultyDTO(id, dto.labelDifficulty()));
    }

    public void delete(Difficulty difficulty){
        if (difficulty.getQuestions() != null && !difficulty.getQuestions().isEmpty()) {
            throw new RessourceNotFoundException(
                    "Difficulty is used by" + difficulty.getQuestions().size()
                            + " question(s) and cannot be deleted");
        }
    }
}
