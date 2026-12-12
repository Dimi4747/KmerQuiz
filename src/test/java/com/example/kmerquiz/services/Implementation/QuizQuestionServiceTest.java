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
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
@ExtendWith(MockitoExtension.class)
class QuizQuestionServiceTest {

    @Mock
    private QuizQuestionRepository quizQuestionRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuizQuestionMapper quizQuestionMapper;

    @InjectMocks
    private QuizQuestionService quizQuestionService;

    @Test
    void addQuestionToQuiz_shouldSaveRelationshipAndReturnDTO() {
        Quiz quiz = new Quiz();
        Question question = new Question();
        QuizQuestion saved = new QuizQuestion();
        QuizQuestionResponseDTO expected = new QuizQuestionResponseDTO(8L, 4L, true);
        IdQuizQuestion id = new IdQuizQuestion(4L, 8L);
        when(quizRepository.findById(4L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findById(8L)).thenReturn(Optional.of(question));
        when(quizQuestionRepository.existsById(id)).thenReturn(false);
        when(quizQuestionRepository.save(any(QuizQuestion.class))).thenReturn(saved);
        when(quizQuestionMapper.toDTO(saved)).thenReturn(expected);

        assertThat(quizQuestionService.addQuestionToQuiz(4L, 8L, true)).isEqualTo(expected);

        ArgumentCaptor<QuizQuestion> captor = ArgumentCaptor.forClass(QuizQuestion.class);
        verify(quizQuestionRepository).save(captor.capture());
        QuizQuestion relation = captor.getValue();
        assertThat(relation.getIdQuizQuestion()).isEqualTo(id);
        assertThat(relation.getQuiz()).isSameAs(quiz);
        assertThat(relation.getQuestion()).isSameAs(question);
        assertThat(relation.isStatus()).isTrue();
    }

    @Test
    void addQuestionToQuiz_shouldThrowWhenQuizDoesNotExist() {
        when(quizRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizQuestionService.addQuestionToQuiz(404L, 8L, true))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Quiz not found: idQuiz=404");

        verifyNoInteractions(questionRepository, quizQuestionRepository, quizQuestionMapper);
    }

    @Test
    void addQuestionToQuiz_shouldThrowWhenQuestionDoesNotExist() {
        when(quizRepository.findById(4L)).thenReturn(Optional.of(new Quiz()));
        when(questionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizQuestionService.addQuestionToQuiz(4L, 404L, true))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: idQuestion=404");

        verifyNoInteractions(quizQuestionRepository, quizQuestionMapper);
    }

    @Test
    void addQuestionToQuiz_shouldRejectDuplicateRelationship() {
        IdQuizQuestion id = new IdQuizQuestion(4L, 8L);
        when(quizRepository.findById(4L)).thenReturn(Optional.of(new Quiz()));
        when(questionRepository.findById(8L)).thenReturn(Optional.of(new Question()));
        when(quizQuestionRepository.existsById(id)).thenReturn(true);

        assertThatThrownBy(() -> quizQuestionService.addQuestionToQuiz(4L, 8L, true))
                .isInstanceOf(DuplicatedRessourceException.class)
                .hasMessage("QuizQuestion already exists for quiz 4 and question 8");

        verify(quizQuestionRepository, never()).save(any());
        verifyNoInteractions(quizQuestionMapper);
    }

    @Test
    void removeQuestionFromQuiz_shouldDeleteExistingRelationship() {
        IdQuizQuestion id = new IdQuizQuestion(4L, 8L);
        when(quizQuestionRepository.existsById(id)).thenReturn(true);

        quizQuestionService.removeQuestionFromQuiz(4L, 8L);

        verify(quizQuestionRepository).deleteById(id);
    }

    @Test
    void removeQuestionFromQuiz_shouldThrowWhenRelationshipDoesNotExist() {
        IdQuizQuestion id = new IdQuizQuestion(4L, 404L);
        when(quizQuestionRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> quizQuestionService.removeQuestionFromQuiz(4L, 404L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("QuizQuestion not found for quiz 4 and question 404");

        verify(quizQuestionRepository, never()).deleteById(any());
    }

    @Test
    void getQuestionsByQuiz_shouldMapRepositoryResults() {
        List<QuizQuestion> entities = List.of(new QuizQuestion());
        List<QuizQuestionResponseDTO> expected = List.of(
                new QuizQuestionResponseDTO(8L, 4L, true));
        when(quizQuestionRepository.findByIdQuizQuestion_IdQuiz(4L)).thenReturn(entities);
        when(quizQuestionMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(quizQuestionService.getQuestionsByQuiz(4L)).isEqualTo(expected);

        verify(quizQuestionMapper).toDTOList(entities);
    }

    @Test
    void getQuizzesByQuestion_shouldMapRepositoryResults() {
        List<QuizQuestion> entities = List.of(new QuizQuestion());
        List<QuizQuestionResponseDTO> expected = List.of(
                new QuizQuestionResponseDTO(8L, 4L, true));
        when(quizQuestionRepository.findByIdQuizQuestion_IdQuestion(8L)).thenReturn(entities);
        when(quizQuestionMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(quizQuestionService.getQuizzesByQuestion(8L)).isEqualTo(expected);

        verify(quizQuestionMapper).toDTOList(entities);
    }

    @Test
    void updateQuizQuestionStatus_shouldUpdateAndReturnRelationship() {
        IdQuizQuestion id = new IdQuizQuestion(4L, 8L);
        QuizQuestion entity = new QuizQuestion();
        entity.setIdQuizQuestion(id);
        QuizQuestionResponseDTO expected = new QuizQuestionResponseDTO(8L, 4L, false);
        when(quizQuestionRepository.findById(id)).thenReturn(Optional.of(entity));
        when(quizQuestionRepository.save(entity)).thenReturn(entity);
        when(quizQuestionMapper.toDTO(entity)).thenReturn(expected);

        assertThat(quizQuestionService.updateQuizQuestionStatus(4L, 8L, false))
                .isEqualTo(expected);
        assertThat(entity.isStatus()).isFalse();
        verify(quizQuestionRepository).save(entity);
    }

    @Test
    void updateQuizQuestionStatus_shouldThrowWhenRelationshipDoesNotExist() {
        IdQuizQuestion id = new IdQuizQuestion(4L, 404L);
        when(quizQuestionRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizQuestionService.updateQuizQuestionStatus(4L, 404L, true))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("QuizQuestion not found for quiz 4 and question 404");

        verify(quizQuestionRepository, never()).save(any());
        verifyNoInteractions(quizQuestionMapper);
    }
}
