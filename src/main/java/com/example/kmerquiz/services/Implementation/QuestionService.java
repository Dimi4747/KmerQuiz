package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.QuestionRequestDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.mappers.QuestionMapper;
import com.example.kmerquiz.mappers.ResponseMapper;
import com.example.kmerquiz.repositories.CategoryRepository;
import com.example.kmerquiz.repositories.DifficultyRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.ResponceRepository;
import com.example.kmerquiz.services.Interface.QuestionServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Transactional
@Service
public class QuestionService implements QuestionServiceInt {
    private final QuestionRepository questionRepository;
    private final DifficultyRepository difficultyRepository;
    private final CategoryRepository categoryRepository;
    private final ResponceRepository responseRepository;
    private final QuestionMapper questionMapper;
    private final ResponseMapper responseMapper;

    public QuestionService(
            QuestionRepository questionRepository,
            DifficultyRepository difficultyRepository,
            CategoryRepository categoryRepository,
            ResponceRepository responseRepository,
            QuestionMapper questionMapper,
            ResponseMapper responseMapper
    ) {
        this.questionRepository = questionRepository;
        this.difficultyRepository = difficultyRepository;
        this.categoryRepository = categoryRepository;
        this.responseRepository = responseRepository;
        this.questionMapper = questionMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public QuestionResponseDTO createQuestion(QuestionRequestDTO requestDTO) {
        Difficulty difficulty = difficultyRepository.findById(requestDTO.IdDifficulty())
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty", "idDifficulty", requestDTO.IdDifficulty()));

        List<Category> categories = findCategories(requestDTO.IdCategory());

        Question question = questionMapper.toEntity(requestDTO);
        question.setDifficulty(difficulty);
        question.setCategories(categories);

        Question savedQuestion = questionRepository.save(question);
        return mapToDetailedDTO(savedQuestion);
    }

    @Override
    public QuestionResponseDTO updateQuestion(Long IdQuestion, QuestionRequestDTO requestDTO) {
        Question existingQuestion = questionRepository.findById(IdQuestion)
                .orElseThrow(() -> new RessourceNotFoundException("Question", "idQuestion", IdQuestion));

        Difficulty difficulty = difficultyRepository.findById(requestDTO.IdDifficulty())
                .orElseThrow(() -> new RessourceNotFoundException("Difficulty", "idDifficulty", requestDTO.IdDifficulty()));

        List<Category> categories = findCategories(requestDTO.IdCategory());

        questionMapper.updateEntityFromDTO(requestDTO, existingQuestion);
        existingQuestion.setDifficulty(difficulty);
        existingQuestion.setCategories(categories);

        Question updatedQuestion = questionRepository.save(existingQuestion);
        return mapToDetailedDTO(updatedQuestion);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponseDTO getQuestionById(Long IdQuestion) {
        Question question = questionRepository.findById(IdQuestion)
                .orElseThrow(() -> new RessourceNotFoundException("Question", "idQuestion", IdQuestion));
        return mapToDetailedDTO(question);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> getAllQuestions() {
        return questionRepository.findAll().stream()
                .map(this::mapToDetailedDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> getQuestionsByDifficulty(Long idDifficulty) {
        return questionRepository.findByDifficulty_IdDifficulty(idDifficulty).stream()
                .map(this::mapToDetailedDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> getQuestionsByCategory(Long idCategory) {
        return questionRepository.findByCategories_IdCategory(idCategory).stream()
                .map(this::mapToDetailedDTO)
                .toList();
    }

    @Override
    public void deleteQuestion(Long IdQuestion) {
        if (!questionRepository.existsById(IdQuestion)) {
            throw new RessourceNotFoundException("Question", "idQuestion", IdQuestion);
        }
        questionRepository.deleteById(IdQuestion);
    }

    private QuestionResponseDTO mapToDetailedDTO(Question question) {
        QuestionResponseDTO baseDTO = questionMapper.toDTO(question);
        List<ResponseResponseDTO> responses = responseMapper.toResponseDTOList(
                responseRepository.findByQuestion_IdQuestion(question.getIdQuestion())
        );

        return new QuestionResponseDTO(
                baseDTO.IdQuestion(),
                baseDTO.questionText1(),
                baseDTO.questionText2(),
                baseDTO.questionText3(),
                baseDTO.durationQuestion(),
                baseDTO.difficulty(),
                baseDTO.category(),
                responses != null ? responses : new ArrayList<>(),
                baseDTO.ressources() != null ? baseDTO.ressources() : new ArrayList<>()
        );
    }

    private List<Category> findCategories(List<Long> categoryIds) {
        List<Category> categories = categoryRepository.findAllById(categoryIds);
        if (categories.size() != categoryIds.size()) {
            throw new RessourceNotFoundException("One or more categories not found: " + categoryIds);
        }
        return categories;
    }
}
