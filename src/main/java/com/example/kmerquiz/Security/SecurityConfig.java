package com.example.kmerquiz.Security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.config.Customizer;


import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API sans session et authentifiée par en-tête : pas de CSRF
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    AUDIT.warn("UNAUTHENTICATED_ACCESS uri={} ip={}",
                            request.getRequestURI(),
                            request.getRemoteAddr());

                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                }).accessDeniedHandler((request, response, accessDeniedException) -> {
                    AUDIT.warn("FORBIDDEN_ACCESS uri={} ip={}",
                            request.getRequestURI(),
                            request.getRemoteAddr());
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                }));
        configureAuthorization(http);
        http
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void configureAuthorization(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/categories",
                                "/api/difficulties", "/api/gains", "/api/questions",
                                "/api/questions/*/responses", "/api/quizzes",
                                "/api/quiz-questions", "/api/ressources")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**",
                                "/api/difficulties/**", "/api/gains/**",
                                "/api/questions/**", "/api/quizzes/**",
                                "/api/responses/**", "/api/ressources/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**",
                                "/api/difficulties/**", "/api/gains/**",
                                "/api/questions/**", "/api/quizzes/**",
                                "/api/quiz-questions/**", "/api/responses/**",
                                "/api/ressources/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/parties/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/parties/**",
                                "/api/quiz-questions/**", "/api/user-parties/*/*/score")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/parties/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/user-gains/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/user-gains/**")
                                .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/user-gains/gain/**")
                                .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/**")
                                .hasAnyRole("PLAYER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/parties",
                                "/api/user-parties/*/*")
                                .hasAnyRole("PLAYER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/user-parties/*/*")
                                .hasAnyRole("PLAYER", "ADMIN")
                        .anyRequest().authenticated());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Utilisé par l'AuthController pour vérifier pseudo + mot de passe au login.
    // Il s'appuie automatiquement sur ton UserPrincipalService et le PasswordEncoder.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}