package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.QuizQuestionResponseDTO;
import com.example.kmerquiz.entities.IdQuizQuestion;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Quiz;
import com.example.kmerquiz.entities.QuizQuestion;
import com.example.kmerquiz.mappers.QuizQuestionMapper;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.QuizQuestionRepository;
import com.example.kmerquiz.repositories.QuizRepository;
import com.example.kmerquiz.services.Interface.QuizQuestionServeiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuizQuestionService implements QuizQuestionServeiceInt {

    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizQuestionMapper quizQuestionMapper;

    public QuizQuestionService(
            QuizQuestionRepository quizQuestionRepository,
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            QuizQuestionMapper quizQuestionMapper
    ) {
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizQuestionMapper = quizQuestionMapper;
    }

    @Override
    public QuizQuestionResponseDTO addQuestionToQuiz(Long IdQuiz, Long IdQuestion, boolean status) {
        Quiz quiz = quizRepository.findById(IdQuiz)
                .orElseThrow(() -> new RessourceNotFoundException("Quiz", "idQuiz", IdQuiz));

        Question question = questionRepository.findById(IdQuestion)
                .orElseThrow(() -> new RessourceNotFoundException("Question", "idQuestion", IdQuestion));

        IdQuizQuestion id = new IdQuizQuestion(IdQuiz, IdQuestion);
        if (quizQuestionRepository.existsById(id)) {
            throw new DuplicatedRessourceException("QuizQuestion already exists for quiz " + IdQuiz + " and question " + IdQuestion);
        }

        QuizQuestion quizQuestion = new QuizQuestion();
        quizQuestion.setIdQuizQuestion(id);
        quizQuestion.setQuiz(quiz);
        quizQuestion.setQuestion(question);
        quizQuestion.setStatus(status);

        QuizQuestion saved = quizQuestionRepository.save(quizQuestion);
        return quizQuestionMapper.toDTO(saved);
    }

    @Override
    public void removeQuestionFromQuiz(Long IdQuiz, Long IdQuestion) {
        IdQuizQuestion id = new IdQuizQuestion(IdQuiz, IdQuestion);
        if (!quizQuestionRepository.existsById(id)) {
            throw new RessourceNotFoundException("QuizQuestion not found for quiz " + IdQuiz + " and question " + IdQuestion);
        }
        quizQuestionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizQuestionResponseDTO> getQuestionsByQuiz(Long idQuiz) {
        return quizQuestionMapper.toDTOList(quizQuestionRepository.findByIdQuizQuestion_IdQuiz(idQuiz));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizQuestionResponseDTO> getQuizzesByQuestion(Long idQuestion) {
        return quizQuestionMapper.toDTOList(quizQuestionRepository.findByIdQuizQuestion_IdQuestion(idQuestion));
    }

    @Override
    public QuizQuestionResponseDTO updateQuizQuestionStatus(Long IdQuiz, Long IdQuestion, boolean status) {
        IdQuizQuestion id = new IdQuizQuestion(IdQuiz, IdQuestion);
        QuizQuestion quizQuestion = quizQuestionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException(
                        "QuizQuestion not found for quiz " + IdQuiz + " and question " + IdQuestion));

        quizQuestion.setStatus(status);
        QuizQuestion updated = quizQuestionRepository.save(quizQuestion);
        return quizQuestionMapper.toDTO(updated);
    }

}
