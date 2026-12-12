package com.example.kmerquiz.repositories;

import com.example.kmerquiz.entities.Category;
import com.example.kmerquiz.entities.Difficulty;
import com.example.kmerquiz.entities.Gain;
import com.example.kmerquiz.entities.IdQuizQuestion;
import com.example.kmerquiz.entities.IdUserGain;
import com.example.kmerquiz.entities.IdUserParty;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.Quiz;
import com.example.kmerquiz.entities.QuizQuestion;
import com.example.kmerquiz.entities.Resources;
import com.example.kmerquiz.entities.Response;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.entities.UserGain;
import com.example.kmerquiz.entities.UserParty;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.TypeGain;
import com.example.kmerquiz.utils.TypeRessources;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryDataJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DifficultyRepository difficultyRepository;

    @Autowired
    private GainRepository gainRepository;

    @Autowired
    private PartyRepository partyRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private ResponceRepository responseRepository;

    @Autowired
    private RessourceRepository ressourceRepository;

    @Autowired
    private QuizQuestionRepository quizQuestionRepository;

    @Autowired
    private UserPartyRepository userPartyRepository;

    @Autowired
    private UserGainRepository userGainRepository;

    @Test
    void categoryRepository_shouldSupportCrudAndCaseInsensitiveQueries() {
        Category saved = categoryRepository.saveAndFlush(category("History"));

        assertThat(categoryRepository.findById(saved.getIdCategory()))
                .get()
                .extracting(Category::getLabelCategory)
                .isEqualTo("History");
        assertThat(categoryRepository.existsByLabelCategoryIgnoreCase("HISTORY")).isTrue();
        assertThat(categoryRepository.existsByLabelCategoryIgnoreCaseAndIdCategoryNot(
                "history", saved.getIdCategory())).isFalse();
        assertThat(categoryRepository.existsByLabelCategoryIgnoreCaseAndIdCategoryNot(
                "history", saved.getIdCategory() + 1)).isTrue();
        assertThat(categoryRepository.findAllByLabelCategoryContainingIgnoreCase("ist"))
                .extracting(Category::getIdCategory)
                .containsExactly(saved.getIdCategory());
        assertThat(categoryRepository.findById(-1L)).isEmpty();

        saved.setLabelCategory("World History");
        categoryRepository.saveAndFlush(saved);
        assertThat(categoryRepository.findById(saved.getIdCategory()).orElseThrow().getLabelCategory())
                .isEqualTo("World History");

        categoryRepository.delete(saved);
        assertThat(categoryRepository.existsById(saved.getIdCategory())).isFalse();
    }

    @Test
    void difficultyRepository_shouldSupportCaseInsensitiveSearchAndDuplicateChecks() {
        Difficulty saved = difficultyRepository.saveAndFlush(difficulty("Advanced"));
        difficultyRepository.saveAndFlush(difficulty("Beginner"));

        assertThat(difficultyRepository.findByLabelDifficultyIgnoreCase("aDvAnCeD"))
                .get()
                .extracting(Difficulty::getIdDifficulty)
                .isEqualTo(saved.getIdDifficulty());
        assertThat(difficultyRepository.findAllByLabelDifficultyContainingIgnoreCase("van"))
                .extracting(Difficulty::getLabelDifficulty)
                .containsExactly("Advanced");
        assertThat(difficultyRepository.existsByLabelDifficultyIgnoreCase("ADVANCED")).isTrue();
        assertThat(difficultyRepository.existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot(
                "advanced", saved.getIdDifficulty())).isFalse();
        assertThat(difficultyRepository.existsBylabelDifficultyIgnoreCaseAndIdDifficultyNot(
                "advanced", saved.getIdDifficulty() + 1)).isTrue();
        assertThat(difficultyRepository.findByLabelDifficultyIgnoreCase("missing")).isEmpty();
    }

    @Test
    void userRepository_shouldFindByUsernameEmailAndIgnoreCase() {
        User alice = userRepository.saveAndFlush(user("user-1", "Alice", "alice@example.test"));
        userRepository.saveAndFlush(user("user-2", "Bob", "bob@example.test"));

        assertThat(userRepository.findByPseudoUser("Alice").getIdUser()).isEqualTo(alice.getIdUser());
        assertThat(userRepository.findByPseudoUserIgnoreCase("ALICE"))
                .get()
                .extracting(User::getIdUser)
                .isEqualTo("user-1");
        assertThat(userRepository.findAllByPseudoUserContainingIgnoreCaseOrEmailUserContainingIgnoreCase(
                "ali", "bob@example"))
                .extracting(User::getIdUser)
                .containsExactlyInAnyOrder("user-1", "user-2");
        assertThat(userRepository.existsByPseudoUser("Alice")).isTrue();
        assertThat(userRepository.existsByEmailUser("alice@example.test")).isTrue();
        assertThat(userRepository.existsByPseudoUserIgnoreCase("ALICE")).isTrue();
        assertThat(userRepository.findByPseudoUserIgnoreCase("missing")).isEmpty();
    }

    @Test
    void userRepository_shouldEnforceUniqueUsernameAndEmail() {
        userRepository.saveAndFlush(user("user-1", "Alice", "alice@example.test"));

        assertThatThrownBy(() -> userRepository.saveAndFlush(
                user("user-2", "Alice", "different@example.test")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void gainRepository_shouldFilterByTypeMinimumScoreAndCaseInsensitiveLabel() {
        Gain cash = gain("Cash prize", 100, TypeGain.MONEY);
        gainRepository.saveAndFlush(cash);
        gainRepository.saveAndFlush(gain("Donation", 250, TypeGain.DONATION));
        gainRepository.saveAndFlush(gain("Grand prize", 500, TypeGain.MONEY));

        assertThat(gainRepository.findByTypeGain(TypeGain.MONEY))
                .extracting(Gain::getLabelGain)
                .containsExactlyInAnyOrder("Cash prize", "Grand prize");
        assertThat(gainRepository.findAllByTypeGain(TypeGain.DONATION))
                .extracting(Gain::getLabelGain)
                .containsExactly("Donation");
        assertThat(gainRepository.findByScoreMinLessThanEqual(250))
                .extracting(Gain::getLabelGain)
                .containsExactlyInAnyOrder("Cash prize", "Donation");
        assertThat(gainRepository.findByLabelGainIgnoreCase("CASH PRIZE"))
                .get()
                .extracting(Gain::getIdGain)
                .isEqualTo(cash.getIdGain());
        assertThat(gainRepository.findByLabelGainIgnoreCase("missing")).isEmpty();
    }

    @Test
    void partyRepository_shouldFilterByPlayStatusAndReturnEmptyWhenUnmatched() {
        Party inProgress = party(PlayStatus.IN_PROGRESS, 4);
        partyRepository.saveAndFlush(inProgress);
        partyRepository.saveAndFlush(party(PlayStatus.FINISH, 2));

        assertThat(partyRepository.findByPlayStatus(PlayStatus.IN_PROGRESS))
                .extracting(Party::getCodeParty)
                .containsExactly(inProgress.getCodeParty());
        assertThat(partyRepository.findByPlayStatus(PlayStatus.NOT_STANDBY)).isEmpty();
    }

    @Test
    void questionRepository_shouldSearchByDifficultyAndCategoryRelations() {
        Difficulty difficulty = difficultyRepository.saveAndFlush(difficulty("Advanced"));
        Category category = categoryRepository.saveAndFlush(category("History"));
        Question linked = question("Linked question", difficulty, List.of(category));
        questionRepository.saveAndFlush(linked);
        questionRepository.saveAndFlush(question("Other question", null, List.of()));

        assertThat(questionRepository.findAllByCategories_IdCategory(category.getIdCategory()))
                .extracting(Question::getIdQuestion)
                .containsExactly(linked.getIdQuestion());
        assertThat(questionRepository.findByCategories_IdCategory(category.getIdCategory()))
                .extracting(Question::getIdQuestion)
                .containsExactly(linked.getIdQuestion());
        assertThat(questionRepository.findAllByDifficulty_IdDifficulty(difficulty.getIdDifficulty()))
                .extracting(Question::getIdQuestion)
                .containsExactly(linked.getIdQuestion());
        assertThat(questionRepository.findByDifficulty_IdDifficulty(difficulty.getIdDifficulty()))
                .extracting(Question::getIdQuestion)
                .containsExactly(linked.getIdQuestion());
        assertThat(questionRepository.findByCategories_IdCategory(-1L)).isEmpty();
    }

    @Test
    void responseRepository_shouldFindResponsesThroughQuestionRelation() {
        Question question = questionRepository.saveAndFlush(question("Question", null, List.of()));
        Response response = new Response();
        response.setLabelResponse("Correct answer");
        response.setCorrect(true);
        response.setQuestion(question);
        response = responseRepository.saveAndFlush(response);

        assertThat(responseRepository.findAllByQuestion_IdQuestion(question.getIdQuestion()))
                .extracting(Response::getIdResponse)
                .containsExactly(response.getIdResponse());
        assertThat(responseRepository.findByQuestion_IdQuestion(question.getIdQuestion()))
                .extracting(Response::getIdResponse)
                .containsExactly(response.getIdResponse());
        assertThat(responseRepository.findByQuestion_IdQuestion(-1L)).isEmpty();
    }

    @Test
    void resourceRepository_shouldFilterByTypeQuestionAndGainRelations() {
        Question question = questionRepository.saveAndFlush(question("Question", null, List.of()));
        Gain gain = gainRepository.saveAndFlush(gain("Prize", 10, TypeGain.MONEY));
        Resources image = ressource(TypeRessources.IMAGE, question, null);
        Resources video = ressource(TypeRessources.VIDEO, null, gain);
        ressourceRepository.saveAndFlush(image);
        ressourceRepository.saveAndFlush(video);

        assertThat(ressourceRepository.findByTypeRessources(TypeRessources.IMAGE))
                .extracting(Resources::getIdResource)
                .containsExactly(image.getIdResource());
        assertThat(ressourceRepository.findByQuestion_IdQuestion(question.getIdQuestion()))
                .extracting(Resources::getIdResource)
                .containsExactly(image.getIdResource());
        assertThat(ressourceRepository.findByGain_IdGain(gain.getIdGain()))
                .extracting(Resources::getIdResource)
                .containsExactly(video.getIdResource());
        assertThat(ressourceRepository.findAllByGain_IdGain(gain.getIdGain()))
                .extracting(Resources::getIdResource)
                .containsExactly(video.getIdResource());
        assertThat(ressourceRepository.findByQuestion_IdQuestion(-1L)).isEmpty();
    }

    @Test
    void quizRepository_shouldFindByEndDateAndNestedGainTypeDistinctly() {
        Gain gain = gainRepository.saveAndFlush(gain("Cash prize", 100, TypeGain.MONEY));
        Quiz quiz = quizRepository.saveAndFlush(quiz("Quiz", new Date()));
        Question first = questionRepository.saveAndFlush(question("First", null, List.of()));
        Question second = questionRepository.saveAndFlush(question("Second", null, List.of()));
        ressourceRepository.saveAndFlush(ressource(TypeRessources.IMAGE, first, gain));
        ressourceRepository.saveAndFlush(ressource(TypeRessources.IMAGE, second, gain));
        saveQuizQuestion(quiz, first);
        saveQuizQuestion(quiz, second);

        assertThat(quizRepository.findAllByEndDateQuiz(quiz.getEndDateQuiz()))
                .extracting(Quiz::getIdQuiz)
                .containsExactly(quiz.getIdQuiz());
        assertThat(quizRepository.findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(
                TypeGain.MONEY))
                .extracting(Quiz::getIdQuiz)
                .containsExactly(quiz.getIdQuiz());
        assertThat(quizRepository.findDistinctByQuizQuestions_Question_Resources_Gain_typeGain(
                TypeGain.DONATION)).isEmpty();
    }

    @Test
    void quizQuestionRepository_shouldQueryCompositeIdByEachComponent() {
        Quiz quiz = quizRepository.saveAndFlush(quiz("Quiz", null));
        Question question = questionRepository.saveAndFlush(question("Question", null, List.of()));
        QuizQuestion association = saveQuizQuestion(quiz, question);

        assertThat(quizQuestionRepository.findByIdQuizQuestion_IdQuiz(quiz.getIdQuiz()))
                .containsExactly(association);
        assertThat(quizQuestionRepository.findByIdQuizQuestion_IdQuestion(question.getIdQuestion()))
                .containsExactly(association);
        assertThat(quizQuestionRepository.findById(new IdQuizQuestion(-1, -1))).isEmpty();
    }

    @Test
    void userPartyRepository_shouldQueryCompositeAssociationsCountAndLeaderboard() {
        User alice = userRepository.saveAndFlush(user("user-1", "Alice", "alice@example.test"));
        User bob = userRepository.saveAndFlush(user("user-2", "Bob", "bob@example.test"));
        Party party = partyRepository.saveAndFlush(party(PlayStatus.IN_PROGRESS, 4));
        UserParty aliceEntry = userPartyRepository.saveAndFlush(userParty(alice, party, 10));
        UserParty bobEntry = userPartyRepository.saveAndFlush(userParty(bob, party, 20));

        assertThat(userPartyRepository.existsByIdUserParty_idUser("user-1")).isTrue();
        assertThat(userPartyRepository.findAllByIdUserParty_idUser("user-1"))
                .containsExactly(aliceEntry);
        assertThat(userPartyRepository.findByIdUserParty_idUser("user-2"))
                .containsExactly(bobEntry);
        assertThat(userPartyRepository.findByIdUserParty_idParty(party.getCodeParty()))
                .containsExactlyInAnyOrder(aliceEntry, bobEntry);
        assertThat(userPartyRepository.countByIdUserParty_idParty(party.getCodeParty())).isEqualTo(2);
        assertThat(userPartyRepository.findByIdUserParty_idPartyOrderByScorePlayerDesc(
                party.getCodeParty()))
                .containsExactly(bobEntry, aliceEntry);
        assertThat(userPartyRepository.findById(new IdUserParty("missing", -1L))).isEmpty();
    }

    @Test
    void userGainRepository_shouldQueryCompositeAssociationsByUserAndGain() {
        User alice = userRepository.saveAndFlush(user("user-1", "Alice", "alice@example.test"));
        Gain cash = gainRepository.saveAndFlush(gain("Cash", 10, TypeGain.MONEY));
        Gain donation = gainRepository.saveAndFlush(gain("Donation", 20, TypeGain.DONATION));
        UserGain cashAssociation = userGainRepository.saveAndFlush(userGain(alice, cash));
        UserGain donationAssociation = userGainRepository.saveAndFlush(userGain(alice, donation));

        assertThat(userGainRepository.existsByIdUserGain_IdUser("user-1")).isTrue();
        assertThat(userGainRepository.findAllByIdUserGain_IdUser("user-1"))
                .containsExactlyInAnyOrder(cashAssociation, donationAssociation);
        assertThat(userGainRepository.findByIdUserGain_IdUser("user-1"))
                .containsExactlyInAnyOrder(cashAssociation, donationAssociation);
        assertThat(userGainRepository.findByIdUserGain_IdGain(cash.getIdGain()))
                .containsExactly(cashAssociation);
        assertThat(userGainRepository.findById(new IdUserGain("missing", -1L))).isEmpty();
    }

    private Category category(String label) {
        Category category = new Category();
        category.setLabelCategory(label);
        return category;
    }

    private Difficulty difficulty(String label) {
        Difficulty difficulty = new Difficulty();
        difficulty.setLabelDifficulty(label);
        return difficulty;
    }

    private Gain gain(String label, double minimumScore, TypeGain type) {
        Gain gain = new Gain();
        gain.setLabelGain(label);
        gain.setScoreMin(minimumScore);
        gain.setTypeGain(type);
        return gain;
    }

    private Party party(PlayStatus status, int maxPlayers) {
        Party party = new Party();
        party.setCreatedParty(new Date());
        party.setMaxPlayersParty(maxPlayers);
        party.setPlayStatus(status);
        return party;
    }

    private User user(String id, String pseudo, String email) {
        User user = new User();
        user.setIdUser(id);
        user.setPseudoUser(pseudo);
        user.setEmailUser(email);
        user.setPhoneUser("555123456");
        user.setPasswordUser("encoded-password");
        user.setInscriptionDateUser(new Date());
        user.setRoleUser(RoleUser.PLAYER);
        return user;
    }

    private Question question(String text, Difficulty difficulty, List<Category> categories) {
        Question question = new Question();
        question.setQuestionText1(text);
        question.setDurationQuestion("30");
        question.setDifficulty(difficulty);
        question.setCategories(categories);
        return question;
    }

    private Quiz quiz(String title, Date endDate) {
        Quiz quiz = new Quiz();
        quiz.setTitleQuiz(title);
        quiz.setDurationQuiz(30);
        quiz.setNbrQuestion(1);
        quiz.setTotalScore(10);
        quiz.setBeginDateQuiz(new Date());
        quiz.setEndDateQuiz(endDate);
        quiz.setStatusQuiz(PlayStatus.NOT_STANDBY);
        return quiz;
    }

    private Resources ressource(TypeRessources type, Question question, Gain gain) {
        Resources resources = new Resources();
        resources.setUrlRessources("https://example.test/resource");
        resources.setDescription("test resource");
        resources.setExtensionRessources("png");
        resources.setTypeRessources(type);
        resources.setQuestion(question);
        resources.setGain(gain);
        return resources;
    }

    private QuizQuestion saveQuizQuestion(Quiz quiz, Question question) {
        QuizQuestion association = new QuizQuestion();
        association.setIdQuizQuestion(new IdQuizQuestion(quiz.getIdQuiz(), question.getIdQuestion()));
        association.setQuiz(quiz);
        association.setQuestion(question);
        association.setStatus(true);
        return quizQuestionRepository.saveAndFlush(association);
    }

    private UserParty userParty(User user, Party party, double score) {
        UserParty association = new UserParty();
        association.setIdUserParty(new IdUserParty(user.getIdUser(), party.getCodeParty()));
        association.setUser(user);
        association.setParty(party);
        association.setScorePlayer(score);
        return association;
    }

    private UserGain userGain(User user, Gain gain) {
        UserGain association = new UserGain();
        association.setIdUserGain(new IdUserGain(user.getIdUser(), gain.getIdGain()));
        association.setUser(user);
        association.setGain(gain);
        association.setGettingDate(new Date());
        return association;
    }
}
