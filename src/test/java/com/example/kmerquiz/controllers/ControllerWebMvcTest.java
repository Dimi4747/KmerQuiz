package com.example.kmerquiz.controllers;

import com.example.kmerquiz.Security.JwtService;
import com.example.kmerquiz.Security.UserPrincipalService;
import com.example.kmerquiz.dto.CategoryDTO;
import com.example.kmerquiz.dto.DifficultyDTO;
import com.example.kmerquiz.dto.GainDTO;
import com.example.kmerquiz.dto.PartyResponseDTO;
import com.example.kmerquiz.dto.QuestionResponseDTO;
import com.example.kmerquiz.dto.QuizQuestionResponseDTO;
import com.example.kmerquiz.dto.QuizResponseDTO;
import com.example.kmerquiz.dto.ResponseResponseDTO;
import com.example.kmerquiz.dto.RessourceResponseDTO;
import com.example.kmerquiz.dto.UserGainDTO;
import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.dto.UserPartyDTO;
import com.example.kmerquiz.services.Interface.CategoryServiceInt;
import com.example.kmerquiz.services.Interface.DifficultyServiceInt;
import com.example.kmerquiz.services.Interface.GainServiceInt;
import com.example.kmerquiz.services.Interface.PartyServiceInt;
import com.example.kmerquiz.services.Interface.QuestionServiceInt;
import com.example.kmerquiz.services.Interface.QuizQuestionServeiceInt;
import com.example.kmerquiz.services.Interface.QuizServiceInt;
import com.example.kmerquiz.services.Interface.ReponseServiceInt;
import com.example.kmerquiz.services.Interface.RessourceServiceInt;
import com.example.kmerquiz.services.Interface.UserGainServiceInt;
import com.example.kmerquiz.services.Interface.UserPartyServiceInt;
import com.example.kmerquiz.services.Interface.UserServiceInt;
import com.example.kmerquiz.services.exceptions.DuplicatedRessourceException;
import com.example.kmerquiz.services.exceptions.RessourceNotFoundException;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.TypeGain;
import com.example.kmerquiz.utils.TypeRessources;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        CategoryController.class,
        DifficultyController.class,
        GainController.class,
        PartyController.class,
        QuestionController.class,
        QuizController.class,
        QuizQuestionController.class,
        ResponseController.class,
        RessourceController.class,
        UserController.class,
        UserGainController.class,
        UserPartyController.class
})
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserPrincipalService userPrincipalService;

    @MockitoBean
    private CategoryServiceInt categoryService;

    @MockitoBean
    private DifficultyServiceInt difficultyService;

    @MockitoBean
    private GainServiceInt gainService;

    @MockitoBean
    private PartyServiceInt partyService;

    @MockitoBean
    private QuestionServiceInt questionService;

    @MockitoBean
    private QuizServiceInt quizService;

    @MockitoBean
    private QuizQuestionServeiceInt quizQuestionService;

    @MockitoBean
    private ReponseServiceInt responseService;

    @MockitoBean
    private RessourceServiceInt ressourceService;

    @MockitoBean
    private UserServiceInt userService;

    @MockitoBean
    private UserGainServiceInt userGainService;

    @MockitoBean
    private UserPartyServiceInt userPartyService;

    @Test
    void categoryEndpoints_shouldReturnCreatedJsonAndSupportFiltering() throws Exception {
        CategoryDTO category = new CategoryDTO(1L, "Maths", "numbers");
        when(categoryService.save(any(CategoryDTO.class))).thenReturn(category);
        when(categoryService.findByLabelCategory("Maths")).thenReturn(List.of(category));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labelCategory\":\"Maths\",\"description\":\"numbers\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.labelCategory").value("Maths"));

        mockMvc.perform(get("/api/categories").param("name", "Maths"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].labelCategory").value("Maths"));

        verify(categoryService).save(any(CategoryDTO.class));
        verify(categoryService).findByLabelCategory("Maths");
    }

    @Test
    void categoryEndpoint_shouldReturnNotFoundProblemForMissingCategory() throws Exception {
        when(categoryService.getCategoryById(404L))
                .thenThrow(new RessourceNotFoundException("Category", "id", 404L));

        mockMvc.perform(get("/api/categories/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Category not found: id=404"));
    }

    @Test
    void categoryEndpoint_shouldReturnConflictForDuplicateCategory() throws Exception {
        when(categoryService.save(any(CategoryDTO.class)))
                .thenThrow(new DuplicatedRessourceException("Category already exists"));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labelCategory\":\"History\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Category already exists"));
    }

    @Test
    void categoryEndpoint_shouldReturnBadRequestForInvalidDtoWithoutCallingService() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labelCategory\":\"abc\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void difficultyEndpoint_shouldReturnSearchResults() throws Exception {
        when(difficultyService.getByLabelDifficulty("normal"))
                .thenReturn(List.of(new DifficultyDTO(2L, "Normal")));

        mockMvc.perform(get("/api/difficulties/search").param("label", "normal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].labelDifficulty").value("Normal"));

        verify(difficultyService).getByLabelDifficulty("normal");
    }

    @Test
    void gainEndpoint_shouldPassEligibleScoreAndSerializeResult() throws Exception {
        when(gainService.getGainsEligibleForScore(25.0))
                .thenReturn(List.of(new GainDTO(3L, 10.0, TypeGain.MONEY, "Cash")));

        mockMvc.perform(get("/api/gains/eligible").param("score", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].labelGain").value("Cash"));

        verify(gainService).getGainsEligibleForScore(25.0);
    }

    @Test
    void partyEndpoint_shouldFilterByStatusQueryParameter() throws Exception {
        when(partyService.getPartiesByStatus(PlayStatus.IN_PROGRESS))
                .thenReturn(List.of(new PartyResponseDTO("12", new Date(), 4, PlayStatus.IN_PROGRESS)));

        mockMvc.perform(get("/api/parties").param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].playStatus").value("IN_PROGRESS"));

        verify(partyService).getPartiesByStatus(PlayStatus.IN_PROGRESS);
        verify(partyService, never()).getAllParties();
    }

    @Test
    void questionEndpoint_shouldSelectDifficultyFilterWhenProvided() throws Exception {
        when(questionService.getQuestionsByDifficulty(7L)).thenReturn(List.of(questionResponse()));

        mockMvc.perform(get("/api/questions").param("difficultyId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].questionText1").value("Question"));

        verify(questionService).getQuestionsByDifficulty(7L);
        verify(questionService, never()).getAllQuestions();
    }

    @Test
    void quizEndpoint_shouldConvertGainTypeAndApplyTopDefault() throws Exception {
        when(quizService.findAllByTyGain("MONEY")).thenReturn(List.of(quizResponse()));
        when(quizService.findByTopQuiz(5)).thenReturn(List.of(quizResponse()));

        mockMvc.perform(get("/api/quizzes/gain-type").param("type", "MONEY"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/quizzes/top"))
                .andExpect(status().isOk());

        verify(quizService).findAllByTyGain("MONEY");
        verify(quizService).findByTopQuiz(5);
    }

    @Test
    void quizQuestionEndpoint_shouldReturnQuizQuestionJson() throws Exception {
        when(quizQuestionService.getQuestionsByQuiz(9L))
                .thenReturn(List.of(new QuizQuestionResponseDTO(4L, 9L, true)));

        mockMvc.perform(get("/api/quiz-questions/quiz/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idQuestion").value(4))
                .andExpect(jsonPath("$[0].status").value(true));

        verify(quizQuestionService).getQuestionsByQuiz(9L);
    }

    @Test
    void responseEndpoint_shouldReturnRequestedResponse() throws Exception {
        when(responseService.findById(5L)).thenReturn(new ResponseResponseDTO(5L, "Yes", true));

        mockMvc.perform(get("/api/responses/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.labelResponse").value("Yes"))
                .andExpect(jsonPath("$.isCorrect").value(true));
    }

    @Test
    void resourceEndpoint_shouldFilterByType() throws Exception {
        when(ressourceService.getRessourcesByType(TypeRessources.IMAGE))
                .thenReturn(List.of(new RessourceResponseDTO("https://example.test/a.png",
                        null, "png", TypeRessources.IMAGE, null, null)));

        mockMvc.perform(get("/api/ressources").param("type", "IMAGE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].typeRessources").value("IMAGE"));

        verify(ressourceService).getRessourcesByType(TypeRessources.IMAGE);
    }

    @Test
    void userEndpoint_shouldApplySearchQuery() throws Exception {
        when(userService.findAllUsersByUserToken("alice")).thenReturn(List.of(userResponse()));

        mockMvc.perform(get("/api/users").param("search", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pseudoUser").value("Alice"));

        verify(userService).findAllUsersByUserToken("alice");
        verify(userService, never()).findAllUsers();
    }

    @Test
    void userGainEndpoint_shouldReturnGainHistory() throws Exception {
        when(userGainService.getGainsByUser("user-1"))
                .thenReturn(List.of(new UserGainDTO("user-1", 6L, null)));

        mockMvc.perform(get("/api/user-gains/user/user-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].IdUser").value("user-1"))
                .andExpect(jsonPath("$[0].IdGain").value(6));

        verify(userGainService).getGainsByUser("user-1");
    }

    @Test
    void userPartyEndpoint_shouldReturnLeaderboard() throws Exception {
        when(userPartyService.getPartyLeaderboard(12L))
                .thenReturn(List.of(new UserPartyDTO("user-1", "12", 25)));

        mockMvc.perform(get("/api/user-parties/party/12/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].score").value(25));

        verify(userPartyService).getPartyLeaderboard(12L);
    }

    @Test
    void authEndpoint_shouldRegisterPlayerAndReturnCreatedTokenResponse() throws Exception {
        UserResponseDTO user = userResponse();
        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(user);
        when(jwtService.generateToken("Alice")).thenReturn("jwt-token");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pseudoUser\":\"Alice\",\"emailUser\":\"alice@example.test\","
                                + "\"phoneUser\":\"555123456\",\"passwordUser\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.pseudoUser").value("Alice"));

        org.mockito.ArgumentCaptor<UserRequestDTO> captor =
                org.mockito.ArgumentCaptor.forClass(UserRequestDTO.class);
        verify(userService).createUser(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getValue().roleUser()).isEqualTo(RoleUser.PLAYER);
    }

    private QuestionResponseDTO questionResponse() {
        return new QuestionResponseDTO(4L, "Question", null, null, 10,
                null, List.of(), List.of(), List.of());
    }

    private QuizResponseDTO quizResponse() {
        return new QuizResponseDTO(9L, "Quiz", null, 10, 1, 10, 0,
                new Date(), null, "user-1", false, PlayStatus.NOT_STANDBY, null, null);
    }

    private UserResponseDTO userResponse() {
        return new UserResponseDTO("user-1", "Alice", "alice@example.test",
                "555123456", null, new Date(), RoleUser.PLAYER, null, 0);
    }
}
