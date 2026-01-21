package com.allegro.zabix.card.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.TestPropertySource;

import com.allegro.zabix.card.data.JwtService;
import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.utils.ConfigProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

@TestPropertySource(locations = "classpath:test.properties")
@SpringBootTest(classes =
{
        ConfigProperties.class, JwtService.class
})
public class JwtServiceTests
{
    private final AppUser user = new AppUser(3, "user-1", "user1@email.com", null, null, "USER");

    @Autowired
    private ConfigProperties configProperties;
    @Autowired
    private JwtService jwtService;

    @Test
    void decode_ShouldReturnDecodedJwt_WhenTokenIsNotExpired()
    {
        Instant expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(30).truncatedTo(ChronoUnit.SECONDS).toInstant();
        String token = generateAccessToken(user, expiresAt);
        Jwt jwt = jwtService.decode(token);

        assertAll(
            () -> assertThat(jwt.getSubject()).isEqualTo(user.getEmail()),
            () -> assertThat(jwt.getClaimAsString("id")).isEqualTo(user.getId().toString()),
            () -> assertThat(jwt.getClaimAsString("name")).isEqualTo(user.getName()),
            () -> assertThat(jwt.getExpiresAt()).isEqualTo(expiresAt)
        );
    }

    @Test
    void decode_ShouldThrow401_WhenTokenIsExpired()
    {
        Instant expiresAt = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(30).truncatedTo(ChronoUnit.SECONDS).toInstant();
        String token = generateAccessToken(user, expiresAt);
        assertThrows(JWTVerificationException.class, () -> jwtService.decode(token));
    }

    @Test
    void accessTokenValidation_ShouldReturnUserId_WhenTokenIsNotExpired()
    {
        Instant expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(30).truncatedTo(ChronoUnit.SECONDS).toInstant();
        String token = generateAccessToken(user, expiresAt);
        Integer actual = jwtService.validateToken(token);

        assertThat(actual).isEqualTo(user.getId());
    }

    @Test
    void accessTokenValidation_ShouldThrow401_WhenTokenIsExpired()
    {
        Instant expiresAt = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(30).truncatedTo(ChronoUnit.SECONDS).toInstant();
        String token = generateAccessToken(user, expiresAt);
        assertThrows(JWTVerificationException.class, () -> jwtService.validateToken(token));
    }

    private String generateAccessToken(AppUser user, Instant expirationTime)
    {
        Algorithm algorithm = Algorithm.HMAC256(configProperties.jwtSecret());

        return JWT.create().withSubject(user.getEmail()).withClaim("id", user.getId()).withClaim("name", user.getName())
            .withExpiresAt(expirationTime).sign(algorithm);
    }
}
