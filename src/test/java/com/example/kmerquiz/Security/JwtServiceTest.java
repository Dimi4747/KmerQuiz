package com.example.kmerquiz.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET =
            "dGVzdC1zZWNyZXQta21lcnF1aXotZXN0bGMtMjAyNi1vaw==";
    private static final SecretKey SECRET_KEY =
            Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 60_000L, 120_000L);
    }

    @Test
    void generateToken_shouldCreateValidTokenWithUsernameAndExpiration() {
        String token = jwtService.generateToken("alice");

        assertThat(token).isNotBlank();
        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.getUsernameFromToken(token)).isEqualTo("alice");

        Claims claims = parse(token);
        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void generateRefreshToken_shouldHaveLongerValidityThanAccessToken() {
        String accessToken = jwtService.generateToken("alice");
        String refreshToken = jwtService.generateRefreshToken("alice");

        assertThat(jwtService.isTokenValid(refreshToken)).isTrue();
        assertThat(jwtService.getUsernameFromToken(refreshToken)).isEqualTo("alice");
        assertThat(parse(refreshToken).getExpiration())
                .isAfter(parse(accessToken).getExpiration());
    }

    @Test
    void isTokenValid_shouldRejectNullAndEmptyTokens() {
        assertThat(jwtService.isTokenValid(null)).isFalse();
        assertThat(jwtService.isTokenValid("")).isFalse();
    }

    @Test
    void isTokenValid_shouldRejectMalformedToken() {
        assertThat(jwtService.isTokenValid("not.a.jwt")).isFalse();
    }

    @Test
    void isTokenValid_shouldRejectTokenSignedWithAnotherKey() {
        SecretKey otherKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        String token = Jwts.builder()
                .setSubject("alice")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(otherKey, SignatureAlgorithm.HS256)
                .compact();

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    void isTokenValid_shouldRejectExpiredToken() {
        Date now = new Date();
        String token = Jwts.builder()
                .setSubject("alice")
                .setIssuedAt(new Date(now.getTime() - 10_000L))
                .setExpiration(new Date(now.getTime() - 1_000L))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();

        assertThat(jwtService.isTokenValid(token)).isFalse();
        assertThatThrownBy(() -> jwtService.getUsernameFromToken(token))
                .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    @Test
    void isTokenValid_shouldRejectTokenWithoutUsername() {
        Date now = new Date();
        String token = Jwts.builder()
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + 60_000L))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    void getUsernameFromToken_shouldRejectMalformedToken() {
        assertThatThrownBy(() -> jwtService.getUsernameFromToken("not.a.jwt"))
                .isInstanceOf(JwtException.class);
    }

    private Claims parse(String token) {
        Jws<Claims> parsed = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token);
        return parsed.getBody();
    }
}
