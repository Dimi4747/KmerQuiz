package com.example.kmerquiz.services.Implementation;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.repositories.QuizRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class QuizServiceTransactionTest {

    @Autowired
    private QuizService quizService;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void save_shouldRollbackQuizWhenQuestionDoesNotExist() {
        User user = createUser();
        long quizCountBefore = quizRepository.count();
        QuizRequestDTO request = request(user.getIdUser(), List.of(Long.MAX_VALUE));

        try {
            assertThatThrownBy(() -> quizService.save(request))
                    .isInstanceOf(RessourceNotFoundException.class)
                    .hasMessage("Question not found: " + Long.MAX_VALUE);

            assertThat(quizRepository.count()).isEqualTo(quizCountBefore);
        } finally {
            userRepository.deleteById(user.getIdUser());
        }
    }

    @Test
    void save_shouldRollbackQuizWhenQuestionIdsAreDuplicated() {
        User user = createUser();
        long quizCountBefore = quizRepository.count();
        QuizRequestDTO request = request(user.getIdUser(), List.of(1L, 1L));

        try {
            assertThatThrownBy(() -> quizService.save(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("A quiz cannot contain the same question more than once");

            assertThat(quizRepository.count()).isEqualTo(quizCountBefore);
        } finally {
            userRepository.deleteById(user.getIdUser());
        }
    }

    private User createUser() {
        String unique = UUID.randomUUID().toString();
        User user = new User();
        user.setIdUser("test-" + unique);
        user.setPseudoUser("p-" + unique);
        user.setEmailUser(unique + "@example.test");
        user.setPhoneUser("699123456");
        user.setPasswordUser("encoded-password");
        user.setInscriptionDateUser(new Date());
        user.setRoleUser(RoleUser.PLAYER);
        user.setUserStatut(UserStatut.ACTIVE);
        return userRepository.saveAndFlush(user);
    }

    private QuizRequestDTO request(String idUser, List<Long> questionIds) {
        return new QuizRequestDTO(
                "Test quiz", "Transaction rollback",
                15, questionIds.size(), 100.0, 0.0,
                new Date(), null, idUser, questionIds,
                PlayStatus.NOT_STANDBY, null, false);
    }
}
