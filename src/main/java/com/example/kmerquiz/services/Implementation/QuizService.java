package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;
import com.example.kmerquiz.entities.IdQuizQuestion;
import com.example.kmerquiz.entities.Quiz;
import com.example.kmerquiz.entities.QuizQuestion;
import com.example.kmerquiz.mappers.QuizMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.QuizRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.Interface.QuizServiceInt;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuizService implements QuizServiceInt {
    private final QuizRepository quizRepository;
    private final QuizMapper quizMapper;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final PartyRepository partyRepository;

    @Override
    @Transactional
    public QuizResponseDTO save(QuizRequestDTO quizRequestDTO) {
        Quiz quiz = quizMapper.toEntity(quizRequestDTO);
        quiz.setUser(userRepository.findById(quizRequestDTO.idUser())
                .orElseThrow(() -> new RessourceNotFoundException("User not found")));
        if (quizRequestDTO.codeParty() != null) {
            quiz.setParties(partyRepository.findById(quizRequestDTO.codeParty())
                    .orElseThrow(() -> new RessourceNotFoundException("Party not found")));
        }
        Quiz saved = quizRepository.save(quiz);
        saved.setQuizQuestions(createQuizQuestions(saved, quizRequestDTO.IdQuestion()));

        QuizResponseDTO response = quizMapper.toDTO(quizRepository.save(saved));

        log.info("Quiz créé avec succès : idQuiz={}, title={}",
                saved.getIdQuiz(), saved.getTitleQuiz());

        return response;
    }

    @Override
    public QuizResponseDTO update(long IdQuiz, QuizRequestDTO quizRequestDTO) {
        Quiz quiz = quizRepository.findById(IdQuiz)
                .orElseThrow(() -> new RessourceNotFoundException("Quiz not found"));
        Quiz updated = quizMapper.toEntity(quizRequestDTO);
        updated.setIdQuiz(IdQuiz);
        updated.setUser(userRepository.findById(quizRequestDTO.idUser())
                .orElseThrow(() -> new RessourceNotFoundException("User not found")));
        if (quizRequestDTO.codeParty() != null) {
            updated.setParties(partyRepository.findById(quizRequestDTO.codeParty())
                    .orElseThrow(() -> new RessourceNotFoundException("Party not found")));
        }
        updated.setQuizQuestions(createQuizQuestions(quiz, quizRequestDTO.IdQuestion()));
        quiz.setQuizQuestions(updated.getQuizQuestions());
        quiz.setTitleQuiz(updated.getTitleQuiz());
        quiz.setDescriptionQuiz(updated.getDescriptionQuiz());
        quiz.setDurationQuiz(updated.getDurationQuiz());
        quiz.setNbrQuestion(updated.getNbrQuestion());
        quiz.setTotalScore(updated.getTotalScore());
        quiz.setScoreMinQuiz(updated.getScoreMinQuiz());
        if (updated.getBeginDateQuiz() != null) {
            quiz.setBeginDateQuiz(updated.getBeginDateQuiz());
        }
        if (updated.getEndDateQuiz() != null) {
            quiz.setEndDateQuiz(updated.getEndDateQuiz());
        }
        quiz.setStatusQuiz(updated.getStatusQuiz());
        quiz.setIsValidatedquiz(updated.getIsValidatedquiz());
        quiz.setUser(updated.getUser());
        quiz.setParties(updated.getParties());
        QuizResponseDTO response = quizMapper.toDTO(quizRepository.save(quiz));

        log.info("Quiz modifié avec succès : idQuiz={}, title={}",
                quiz.getIdQuiz(), quiz.getTitleQuiz());

        return response;
    }

    private List<QuizQuestion> createQuizQuestions(Quiz quiz, List<Long> questionIds) {
        List<QuizQuestion> quizQuestions = new ArrayList<>();
        if (questionIds == null) {
            return quizQuestions;
        }
        if (new HashSet<>(questionIds).size() != questionIds.size()) {
            throw new IllegalArgumentException("A quiz cannot contain the same question more than once");
        }
        for (Long questionId : questionIds) {
            var question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new RessourceNotFoundException("Question not found: " + questionId));
            QuizQuestion quizQuestion = new QuizQuestion();
            quizQuestion.setIdQuizQuestion(new IdQuizQuestion(quiz.getIdQuiz(), questionId));
            quizQuestion.setStatus(true);
            quizQuestion.setQuiz(quiz);
            quizQuestion.setQuestion(question);
            quizQuestions.add(quizQuestion);
        }
        return quizQuestions;
    }

    @Override
    public List<QuizResponseDTO> findAll() {
        List<QuizResponseDTO> quizzes = quizMapper.toDTOList(quizRepository.findAll());

        log.debug("Liste des quiz récupérée avec succès : nombre={}", quizzes.size());

        return quizzes;
    }

    @Override
    public QuizResponseDTO findById(long IdQuiz) {
        QuizResponseDTO response = quizRepository.findById(IdQuiz)
                .map(quizMapper::toDTO)
                .orElseThrow(() -> new RessourceNotFoundException("Quiz not found"));

        log.debug("Quiz récupéré avec succès : idQuiz={}", IdQuiz);

        return response;
    }

    @Override
    public void deleteById(long IdQuiz) {
        if (!quizRepository.existsById(IdQuiz)) {
            throw new RessourceNotFoundException("Quiz not found");
        }
        quizRepository.deleteById(IdQuiz);

        log.debug("Quiz supprimé avec succès : idQuiz={}", IdQuiz);    }

    @Override
    public List<QuizResponseDTO> findAllByEndDate(Date endDate) {
        List<QuizResponseDTO> quizzes =
                quizMapper.toDTOList(quizRepository.findAllByEndDateQuiz(endDate));

        log.debug("Quiz récupérés par date de fin : endDate={}, nombre={}",
                endDate, quizzes.size());

        return quizzes;
    }

    @Override
    public List<QuizResponseDTO> findAllByTyGain(String TypeGain) {
        List<QuizResponseDTO> quizzes =
                quizMapper.toDTOList(quizRepository.findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(
                        com.example.kmerquiz.utils.TypeGain.valueOf(TypeGain)));

        log.debug("Quiz récupérés par type de gain : typeGain={}, nombre={}",
                TypeGain, quizzes.size());

        return quizzes;
    }

    @Override
    public List<QuizResponseDTO> findByTopQuiz(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("The number of quizzes must be positive");
        }
        List<QuizResponseDTO> quizzes = quizMapper.toDTOList(quizRepository.findAll(
                PageRequest.of(0, n, Sort.by(Sort.Direction.DESC, "totalScore"))).getContent());

        log.debug("Top quiz récupérés avec succès : limite={}, nombre={}",
                n, quizzes.size());

        return quizzes;
    }
}
