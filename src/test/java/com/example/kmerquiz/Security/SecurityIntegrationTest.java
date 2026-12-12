package com.example.kmerquiz.Security;

import com.example.kmerquiz.dto.QuizRequestDTO;
import com.example.kmerquiz.entities.IdUserParty;
import com.example.kmerquiz.entities.Party;
import com.example.kmerquiz.entities.Question;
import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.repositories.PartyRepository;
import com.example.kmerquiz.repositories.QuestionRepository;
import com.example.kmerquiz.repositories.QuizQuestionRepository;
import com.example.kmerquiz.repositories.QuizRepository;
import com.example.kmerquiz.repositories.UserPartyRepository;
import com.example.kmerquiz.repositories.UserRepository;
import com.example.kmerquiz.utils.PlayStatus;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserPrincipalService userPrincipalService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PartyRepository partyRepository;

    @Autowired
    private UserPartyRepository userPartyRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizQuestionRepository quizQuestionRepository;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Test
    void logout_shouldRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_shouldAcceptAuthenticatedRequest() throws Exception {
        User user = saveUser("logout-player", RoleUser.PLAYER);
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", bearer(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Déconnexion réussie"));
    }

    @Test
    void protectedEndpoint_shouldRejectRequestsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_shouldRejectMalformedToken() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer not.a.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_shouldRejectExpiredToken() throws Exception {
        User user = saveUser("expired-player", RoleUser.PLAYER);
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        Date now = new Date();
        String expiredToken = Jwts.builder()
                .setSubject(user.getPseudoUser())
                .setIssuedAt(new Date(now.getTime() - 120_000L))
                .setExpiration(new Date(now.getTime() - 60_000L))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @EnumSource(RoleUser.class)
    void protectedEndpoint_shouldAcceptValidJwtAndMapRoleAuthority(RoleUser role) throws Exception {
        User user = saveUser("role-" + role.name().toLowerCase(), role);
        var principal = userPrincipalService.loadUserByUsername(user.getPseudoUser());

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_" + role.name());

        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + jwtService.generateToken(user.getPseudoUser())))
                .andExpect(status().isOk());
    }

    @Test
    void publicUserCreation_shouldAlwaysAssignPlayerRole() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pseudoUser": "attempt-admin",
                                  "emailUser": "attempt-admin@example.test",
                                  "phoneUser": "555123456",
                                  "passwordUser": "secret-password",
                                  "roleUser": "ADMIN"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleUser").value("PLAYER"));

        assertThat(userRepository.findByPseudoUserIgnoreCase("attempt-admin")
                .orElseThrow().getRoleUser()).isEqualTo(RoleUser.PLAYER);
    }

    @Test
    void playerCannotManageUsersOrDeleteQuestions_butAdminCan() throws Exception {
        User player = saveUser("manage-player", RoleUser.PLAYER);
        User admin = saveUser("manage-admin", RoleUser.ADMIN);
        String playerToken = bearer(player);
        String adminToken = bearer(admin);

        Question question = new Question();
        question.setQuestionText1("Role authorization question");
        question.setDurationQuestion("30");
        question = questionRepository.saveAndFlush(question);

        mockMvc.perform(get("/api/users").header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").header("Authorization", adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/questions/" + question.getIdQuestion())
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/questions/" + question.getIdQuestion())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void playerCanOnlyReadAndUpdateTheirOwnProfileAndPersonalData() throws Exception {
        User player = saveUser("owner-player", RoleUser.PLAYER);
        User other = saveUser("other-player", RoleUser.PLAYER);
        String playerToken = bearer(player);
        String otherId = other.getIdUser();

        mockMvc.perform(get("/api/users/" + player.getIdUser())
                        .header("Authorization", playerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users/" + otherId)
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        User admin = saveUser("owner-admin", RoleUser.ADMIN);
        mockMvc.perform(get("/api/users/" + otherId)
                        .header("Authorization", bearer(admin)))
                .andExpect(status().isOk());

        assertOtherUserDataIsForbidden(otherId, playerToken);
        assertPlayerCannotChangeOtherRoles(player, otherId, playerToken);
    }

    private void assertOtherUserDataIsForbidden(String otherId, String playerToken) throws Exception {
        mockMvc.perform(get("/api/users/" + otherId + "/score")
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/" + otherId + "/gains")
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/" + otherId + "/parties")
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/user-gains/user/" + otherId)
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/user-parties/user/" + otherId)
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/user-parties/" + otherId + "/999")
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/user-parties/" + otherId + "/999")
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/users/" + otherId)
                        .header("Authorization", playerToken))
                .andExpect(status().isForbidden());
    }

    private void assertPlayerCannotChangeOtherRoles(
            User player,
            String otherId,
            String playerToken) throws Exception {
        String updateBody = """
                {
                  "pseudoUser": "other-player",
                  "emailUser": "other-player@example.test",
                  "phoneUser": "555123456",
                  "passwordUser": "changed-password",
                  "roleUser": "ADMIN"
                }
                """;
        mockMvc.perform(put("/api/users/" + otherId)
                        .header("Authorization", playerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isForbidden());
        assertThat(userRepository.findById(otherId).orElseThrow().getRoleUser())
                .isEqualTo(RoleUser.PLAYER);

        String selfUpdateBody = """
                {
                  "pseudoUser": "owner-player",
                  "emailUser": "owner-player@example.test",
                  "phoneUser": "555123456",
                  "passwordUser": "changed-password",
                  "roleUser": "ADMIN"
                }
                """;
        mockMvc.perform(put("/api/users/" + player.getIdUser())
                        .header("Authorization", playerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(selfUpdateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleUser").value("PLAYER"));
        assertThat(userRepository.findById(player.getIdUser()).orElseThrow().getRoleUser())
                .isEqualTo(RoleUser.PLAYER);
    }

    @Test
    void registrationAuthenticationQuizAndPartyParticipation_shouldPersistEndToEnd() throws Exception {
        FlowUser flowUser = registerAndLoginFlowUser();
        Party party = createAndJoinParty(flowUser.user(), flowUser.token());
        assertQuizCreationIsAdminOnly(flowUser.user(), party, flowUser.token());
    }

    private FlowUser registerAndLoginFlowUser() throws Exception {
        String registerBody = """
                {
                  "pseudoUser": "flow-player",
                  "emailUser": "flow-player@example.test",
                  "phoneUser": "555123456",
                  "passwordUser": "secret-password"
                }
                """;

        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn();

        String registrationToken = readToken(registration);
        User user = userRepository.findByPseudoUserIgnoreCase("flow-player").orElseThrow();
        assertThat(user.getRoleUser()).isEqualTo(RoleUser.PLAYER);
        assertThat(user.getUserStatut()).isEqualTo(UserStatut.ACTIVE);
        assertThat(user.getPasswordUser()).isNotEqualTo("secret-password");

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pseudoUser\":\"flow-player\",\"passwordUser\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String loginToken = readToken(login);

        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + registrationToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isOk());
        return new FlowUser(user, loginToken);
    }

    private Party createAndJoinParty(User user, String loginToken) throws Exception {
        mockMvc.perform(post("/api/parties")
                        .header("Authorization", "Bearer " + loginToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxPlayersParty\":4,\"playStatus\":\"IN_PROGRESS\"}"))
                .andExpect(status().isCreated());

        Party party = partyRepository.findAll().get(0);
        mockMvc.perform(post("/api/user-parties/" + user.getIdUser() + "/" + party.getCodeParty())
                        .header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.IdUser").value(user.getIdUser()));
        assertThat(userPartyRepository.existsById(
                new IdUserParty(user.getIdUser(), party.getCodeParty()))).isTrue();
        return party;
    }

    private void assertQuizCreationIsAdminOnly(
            User user,
            Party party,
            String loginToken) throws Exception {
        Question question = new Question();
        question.setQuestionText1("Integration question");
        question.setDurationQuestion("30");
        question = questionRepository.saveAndFlush(question);
        QuizRequestDTO quizRequest = new QuizRequestDTO(
                "Integration quiz",
                "created through the API",
                30,
                1,
                10,
                0,
                new Date(System.currentTimeMillis() + 3_600_000L),
                null,
                user.getIdUser(),
                List.of(question.getIdQuestion()),
                PlayStatus.NOT_STANDBY,
                party.getCodeParty(),
                false);

        mockMvc.perform(post("/api/quizzes")
                        .header("Authorization", "Bearer " + loginToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quizRequest)))
                .andExpect(status().isForbidden());

        User admin = saveUser("flow-admin", RoleUser.ADMIN);
        mockMvc.perform(post("/api/quizzes")
                        .header("Authorization", bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quizRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titleQuiz").value("Integration quiz"));

        assertThat(quizRepository.findAll()).hasSize(1);
        assertThat(quizQuestionRepository.findByIdQuizQuestion_IdQuiz(
                quizRepository.findAll().get(0).getIdQuiz()))
                .hasSize(1);
    }

    private User saveUser(String pseudo, RoleUser role) {
        User user = new User();
        user.setIdUser("test-" + pseudo);
        user.setPseudoUser(pseudo);
        user.setEmailUser(pseudo + "@example.test");
        user.setPhoneUser("555123456");
        user.setPasswordUser("encoded-password");
        user.setInscriptionDateUser(new Date());
        user.setRoleUser(role);
        user.setUserStatut(UserStatut.ACTIVE);
        return userRepository.saveAndFlush(user);
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateToken(user.getPseudoUser());
    }

    private String readToken(MvcResult result) throws Exception {
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("token").asText();
    }

    private record FlowUser(User user, String token) {
    }
}
