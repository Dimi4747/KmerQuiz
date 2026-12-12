package com.example.kmerquiz.dto;

import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.TypeGain;
import com.example.kmerquiz.utils.TypeRessources;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void registerRequest_shouldValidateRequiredFieldsEmailAndPasswordLength() {
        assertValid(new RegisterRequestDTO("player", "player@example.com", "phone", null, "password"));
        assertInvalid(new RegisterRequestDTO(null, "not-an-email", " ", null, "short"),
                "pseudoUser", "emailUser", "phoneUser", "passwordUser");
        assertValid(new RegisterRequestDTO("player", null, "phone", null, "password"));
    }

    @Test
    void loginRequest_shouldRequireUsernameAndPassword() {
        assertValid(new LoginRequestDTO("player", "password"));
        assertInvalid(new LoginRequestDTO(" ", null), "pseudoUser", "passwordUser");
    }

    @Test
    void userRequest_shouldEnforceLengthEmailAndRoleConstraints() {
        assertValid(new UserRequestDTO("player123", "player@example.com", "123456789",
                null, "password", RoleUser.PLAYER));
        assertInvalid(new UserRequestDTO("short", "bad-email", "12345678",
                        null, "short", null),
                "pseudoUser", "emailUser", "phoneUser", "passwordUser", "roleUser");
        assertInvalid(new UserRequestDTO("p".repeat(31), null, "1234567890123",
                        null, "password", RoleUser.PLAYER),
                "pseudoUser", "phoneUser");
    }

    @Test
    void categoryDto_shouldRequireLabelWithinConfiguredBounds() {
        assertValid(new CategoryDTO(null, "History", null));
        assertInvalid(new CategoryDTO(null, null, null), "labelCategory");
        assertInvalid(new CategoryDTO(null, "     ", null), "labelCategory");
        assertInvalid(new CategoryDTO(null, "four", null), "labelCategory");
        assertInvalid(new CategoryDTO(null, "x".repeat(101), null), "labelCategory");
    }

    @Test
    void difficultyDto_shouldRequireLabelOfAtLeastSixCharacters() {
        assertValid(new DifficultyDTO(null, "Normal"));
        assertInvalid(new DifficultyDTO(null, null), "labelDifficulty");
        assertInvalid(new DifficultyDTO(null, "   "), "labelDifficulty");
        assertInvalid(new DifficultyDTO(null, "easy"), "labelDifficulty");
    }

    @Test
    void gainDto_shouldRequireTypeAndLabelAndNonNegativeMinimumScore() {
        assertValid(new GainDTO(null, 0, TypeGain.MONEY, "Prize"));
        assertInvalid(new GainDTO(null, -0.01, null, null),
                "scoreMin", "typeGain", "labelGain");
    }

    @Test
    void partyRequest_shouldRequireAtLeastOnePlayerAndAStatus() {
        assertValid(new PartyRequestDTO(1, PlayStatus.NOT_STANDBY));
        assertInvalid(new PartyRequestDTO(0, null), "maxPlayersParty", "playStatus");
        assertInvalid(new PartyRequestDTO(-1, PlayStatus.NOT_STANDBY), "maxPlayersParty");
    }

    @Test
    void quizQuestionRequest_shouldRequireAllReferenceAndStatusFields() {
        assertValid(new QuizQuestionRequestDTO(1L, 2L, true));
        assertInvalid(new QuizQuestionRequestDTO(null, null, null),
                "idQuestion", "idQuiz", "status");
    }

    @Test
    void questionRequest_shouldRequireTextPositiveDurationAndCategories() {
        assertValid(new QuestionRequestDTO("Question?", null, null, 10, null, List.of(1L)));
        assertInvalid(new QuestionRequestDTO(" ", null, null, 0, null, List.of()),
                "questionText1", "durationQuestion", "IdCategory");
        assertInvalid(new QuestionRequestDTO("Question?", null, null, 10, null, null),
                "IdCategory");
    }

    @Test
    void responseRequest_shouldRequireNonBlankLabel() {
        assertValid(new ResponseRequestDTO("Answer", true));
        assertInvalid(new ResponseRequestDTO("", false), "labelResponse");
    }

    @Test
    void quizRequest_shouldEnforceTitleScoresDateOwnerAndStatusConstraints() {
        assertValid(validQuizRequest());
        assertInvalid(new QuizRequestDTO("four", null, 0, 0, 0, -1,
                        pastDate(), null, " ", null, null, null, null),
                "titleQuiz", "durationQuiz", "nbrQuestion", "totalScore", "scoreMinQuiz",
                "beginDateQuiz", "idUser", "statusQuiz");
        assertInvalid(new QuizRequestDTO("x".repeat(151), null, 1, 1, 1, 0,
                        futureDate(), null, "user-1", null, PlayStatus.NOT_STANDBY, null, null),
                "titleQuiz");
    }

    @Test
    void ressourceResponse_shouldRequireUrlExtensionAndType() {
        assertValid(new RessourceResponseDTO("https://example.test/a.png", null, "png",
                TypeRessources.IMAGE, null, null));
        assertInvalid(new RessourceResponseDTO(" ", null, "x".repeat(11),
                        null, null, null),
                "urlRessources", "extensionRessources", "typeRessources");
    }

    @Test
    void userParty_shouldRequireIdsAndNonNegativeScore() {
        assertValid(new UserPartyDTO("user-1", "party-1", 0));
        assertInvalid(new UserPartyDTO(null, " ", -0.5),
                "IdUser", "codeParty", "score");
    }

    @Test
    void userGain_shouldRequireUserAndGainIds() {
        assertValid(new UserGainDTO("user-1", 1L, null));
        assertInvalid(new UserGainDTO(null, null, null), "IdUser", "IdGain");
    }

    private static QuizRequestDTO validQuizRequest() {
        return new QuizRequestDTO("History quiz", null, 10, 5, 50, 0,
                futureDate(), null, "user-1", List.of(1L), PlayStatus.NOT_STANDBY, null, false);
    }

    private static Date futureDate() {
        return Date.from(LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static Date pastDate() {
        return Date.from(LocalDate.now().minusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private void assertValid(Object dto) {
        assertThat(validator.validate(dto)).isEmpty();
    }

    private void assertInvalid(Object dto, String... expectedFields) {
        Set<ConstraintViolation<Object>> violations = validator.validate(dto);
        Set<String> actualFields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());

        assertThat(actualFields).containsExactlyInAnyOrder(expectedFields);
    }
}
