package com.example.kmerquiz.controllers;

import com.example.kmerquiz.Security.JwtService;
import com.example.kmerquiz.Security.UserPrincipal;
import com.example.kmerquiz.dto.AuthResponse;
import com.example.kmerquiz.dto.LoginRequestDTO;
import com.example.kmerquiz.dto.RegisterRequestDTO;
import com.example.kmerquiz.dto.UserRequestDTO;
import com.example.kmerquiz.dto.UserResponseDTO;
import com.example.kmerquiz.services.Interface.UserServiceInt;
import com.example.kmerquiz.utils.RoleUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserServiceInt userService;
    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequestDTO request) {
        // Vérifie pseudo + mot de passe (via UserPrincipalService et BCrypt).
        // Lève une AuthenticationException si les identifiants sont faux.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.pseudoUser(), request.passwordUser()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal.getUsername());
        UserResponseDTO user = userService.findUserById(principal.getIdUser());

        return ResponseEntity.ok(new AuthResponse(token, "Bearer", user));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequestDTO request) {
        // Le rôle est imposé côté serveur : le client ne le choisit jamais
        UserRequestDTO userRequest = new UserRequestDTO(
                request.pseudoUser(),
                request.emailUser(),
                request.phoneUser(),
                request.avatarUser(),
                request.passwordUser(),
                RoleUser.PLAYER);

        UserResponseDTO user = userService.createUser(userRequest);
        AUDIT.info("REGISTER user={} role={}",
                user.pseudoUser(),
                user.roleUser());
        // Pas besoin de réauthentifier : on vient de créer le compte
        String token = jwtService.generateToken(request.pseudoUser());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, "Bearer", user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication != null
                ? authentication.getName()
                : "anonymous";

        AUDIT.info("LOGOUT user={}", username);

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
                Map.of("message", "Déconnexion réussie")
        );
    }
}