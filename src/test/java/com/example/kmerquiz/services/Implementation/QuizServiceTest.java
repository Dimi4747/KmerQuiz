package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.Quiz;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.mappers.QuizMapper;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.QuizRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.TypeGain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    // QuizService a 5 dépendances : il faut un mock pour chacune
    @Mock QuizRepository quizRepository;
    @Mock QuizMapper quizMapper;
    @Mock UserRepository userRepository;
    @Mock QuestionRepository questionRepository;
    @Mock PartyRepository partyRepository;
    @InjectMocks QuizService quizService;

    private static final String ID_USER = "PYR2026123456";

    // Ordre des composants de QuizRequestDTO : titre, description, durée, nbr de questions,
    // score total, score minimum, début, fin, idUser, ids des questions, statut, codeParty, validé
    private QuizRequestDTO request(Date begin, Long codeParty, List<Long> questionIds) {
        return new QuizRequestDTO(
                "Culture Cameroun", "Histoire et géographie",
                15, 10, 100.0, 50.0,
                begin, null,
                ID_USER, questionIds,
                PlayStatus.NOT_STANDBY, codeParty, false);
    }

    // ---------- save ----------

    @Test
    @DisplayName("save : rattache l'utilisateur et la partie au quiz, puis l'enregistre")
    void save_shouldAttachUserAndParty() {
        // Arrange
        User user = new User();
        user.setIdUser(ID_USER);
        Party party = new Party();
        party.setCodeParty(1L);
        Quiz entity = new Quiz();
        when(quizMapper.toEntity(any())).thenReturn(entity);
        when(userRepository.findById(ID_USER)).thenReturn(Optional.of(user));
        when(partyRepository.findById(1L)).thenReturn(Optional.of(party));
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        quizService.save(request(new Date(), 1L, null));

        // Assert
        assertThat(entity.getUser()).isSameAs(user);
        assertThat(entity.getParties()).isSameAs(party);
        verify(quizRepository, times(2)).save(any(Quiz.class)); // save puis re-save avec les questions
    }

    @Test
    @DisplayName("save : exception si l'utilisateur n'existe pas, rien n'est enregistré")
    void save_shouldThrow_whenUserDoesNotExist() {
        when(quizMapper.toEntity(any())).thenReturn(new Quiz());
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizService.save(request(new Date(), null, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("User not found");
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("save : exception si la partie n'existe pas, rien n'est enregistré")
    void save_shouldThrow_whenPartyDoesNotExist() {
        when(quizMapper.toEntity(any())).thenReturn(new Quiz());
        when(userRepository.findById(ID_USER)).thenReturn(Optional.of(new User()));
        when(partyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizService.save(request(new Date(), 99L, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Party not found");
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("save : refuse deux fois la même question dans un quiz")
    void save_shouldReject_duplicatedQuestionIds() {
        when(quizMapper.toEntity(any())).thenReturn(new Quiz());
        when(userRepository.findById(ID_USER)).thenReturn(Optional.of(new User()));
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> quizService.save(request(new Date(), null, List.of(1L, 1L))))
                .isInstanceOf(IllegalArgumentException.class);
        // À noter dans le compte rendu : le quiz a déjà été enregistré avant que l'exception
        // soit levée, car QuizService n'est pas @Transactional (écriture partielle possible).
    }

    // ---------- update ----------

    @Test
    @DisplayName("update : conserve la date de début existante quand la requête n'en fournit pas")
    void update_shouldKeepBeginDate_whenRequestDateIsNull() {
        Date original = new Date(1_800_000_000_000L);
        Quiz existing = new Quiz();
        existing.setBeginDateQuiz(original);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(quizMapper.toEntity(any())).thenReturn(new Quiz()); // aucune date, comme la requête
        when(userRepository.findById(ID_USER)).thenReturn(Optional.of(new User()));
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));

        quizService.update(1L, request(null, null, null));

        assertThat(existing.getBeginDateQuiz()).isEqualTo(original);
    }

    // ---------- deleteById ----------

    @Test
    @DisplayName("deleteById : exception si le quiz est absent, aucune suppression")
    void deleteById_shouldThrow_whenQuizIsAbsent() {
        when(quizRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> quizService.deleteById(99L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Quiz not found");
        verify(quizRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("deleteById : supprime le quiz quand il existe")
    void deleteById_shouldDelete_whenQuizExists() {
        when(quizRepository.existsById(5L)).thenReturn(true);

        quizService.deleteById(5L);

        verify(quizRepository).deleteById(5L);
    }

    // ---------- findById ----------

    @Test
    @DisplayName("findById : renvoie le DTO produit par le mapper")
    void findById_shouldReturnMappedDto() {
        Quiz quiz = new Quiz();
        QuizResponseDTO dto = mock(QuizResponseDTO.class); // un record est final : Mockito 5 sait le simuler
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizMapper.toDTO(quiz)).thenReturn(dto);

        assertThat(quizService.findById(1L)).isSameAs(dto);
    }

    @Test
    @DisplayName("findById : exception si le quiz est absent")
    void findById_shouldThrow_whenQuizIsAbsent() {
        when(quizRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizService.findById(99L))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Quiz not found");
    }

    @Test
    @DisplayName("findAll : retourne les quiz convertis en DTO")
    void findAll_shouldMapRepositoryResults() {
        List<Quiz> entities = List.of(new Quiz());
        List<QuizResponseDTO> expected = List.of(mock(QuizResponseDTO.class));
        when(quizRepository.findAll()).thenReturn(entities);
        when(quizMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(quizService.findAll()).isEqualTo(expected);

        verify(quizMapper).toDTOList(entities);
    }

    @Test
    @DisplayName("findAllByEndDate : recherche et convertit les quiz")
    void findAllByEndDate_shouldSearchAndMapResults() {
        Date endDate = new Date(1_800_000_000_000L);
        List<Quiz> entities = List.of(new Quiz());
        List<QuizResponseDTO> expected = List.of(mock(QuizResponseDTO.class));
        when(quizRepository.findAllByEndDateQuiz(endDate)).thenReturn(entities);
        when(quizMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(quizService.findAllByEndDate(endDate)).isEqualTo(expected);

        verify(quizRepository).findAllByEndDateQuiz(endDate);
        verify(quizMapper).toDTOList(entities);
    }

    @Test
    @DisplayName("findAllByTyGain : recherche par type de gain et convertit les quiz")
    void findAllByTyGain_shouldSearchAndMapResults() {
        List<Quiz> entities = List.of(new Quiz());
        List<QuizResponseDTO> expected = List.of(mock(QuizResponseDTO.class));
        when(quizRepository.findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(TypeGain.MONEY))
                .thenReturn(entities);
        when(quizMapper.toDTOList(entities)).thenReturn(expected);

        assertThat(quizService.findAllByTyGain("MONEY")).isEqualTo(expected);

        verify(quizRepository)
                .findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(TypeGain.MONEY);
        verify(quizMapper).toDTOList(entities);
    }

    @Test
    @DisplayName("findAllByTyGain : rejette un type inconnu sans interroger le repository")
    void findAllByTyGain_shouldRejectUnknownType() {
        assertThatThrownBy(() -> quizService.findAllByTyGain("UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(quizRepository, quizMapper);
    }

    // ---------- findByTopQuiz ----------

    @ParameterizedTest(name = "n = {0} est refusé")
    @ValueSource(ints = {0, -1, -50})
    void findByTopQuiz_shouldReject_nonPositiveN(int n) {
        assertThatThrownBy(() -> quizService.findByTopQuiz(n))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(quizRepository);
    }

    @Test
    @DisplayName("findByTopQuiz : demande la première page, triée par score total décroissant")
    void findByTopQuiz_shouldAskForFirstPage_sortedByTotalScoreDesc() {
        when(quizRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        quizService.findByTopQuiz(3);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(quizRepository).findAll(captor.capture());
        Pageable page = captor.getValue();
        assertThat(page.getPageNumber()).isZero();
        assertThat(page.getPageSize()).isEqualTo(3);
        assertThat(page.getSort().getOrderFor("totalScore").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    @DisplayName("save : exception si une question n'existe pas")
    void save_shouldThrow_whenQuestionDoesNotExist() {
        when(quizMapper.toEntity(any())).thenReturn(new Quiz());
        when(userRepository.findById(ID_USER))
                .thenReturn(Optional.of(new User()));
        when(quizRepository.save(any(Quiz.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(questionRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                quizService.save(request(new Date(), null, List.of(99L))))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Question not found: 99");
    }

    @Test
    @DisplayName("update : conserve la date de fin existante si elle est absente de la requête")
    void update_shouldKeepEndDate_whenRequestDateIsNull() {
        Date originalEndDate = new Date(1_800_000_000_000L);

        Quiz existing = new Quiz();
        existing.setEndDateQuiz(originalEndDate);

        when(quizRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(quizMapper.toEntity(any()))
                .thenReturn(new Quiz());
        when(userRepository.findById(ID_USER))
                .thenReturn(Optional.of(new User()));
        when(quizRepository.save(any(Quiz.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        quizService.update(1L, request(null, null, null));

        assertThat(existing.getEndDateQuiz()).isEqualTo(originalEndDate);
    }

    @Test
    @DisplayName("update : exception si le quiz n'existe pas")
    void update_shouldThrow_whenQuizDoesNotExist() {
        when(quizRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                quizService.update(99L, request(null, null, null)))
                .isInstanceOf(RessourceNotFoundException.class)
                .hasMessage("Quiz not found");

        verifyNoInteractions(userRepository);
        verify(quizRepository, never()).save(any());
    }

}