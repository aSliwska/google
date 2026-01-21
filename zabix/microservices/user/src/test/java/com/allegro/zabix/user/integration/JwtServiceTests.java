package com.allegro.zabix.user.integration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.TestPropertySource;

import com.allegro.zabix.user.data.auth.JwtService;
import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.utils.ConfigProperties;
import com.auth0.jwt.exceptions.JWTVerificationException;

@TestPropertySource(locations = "classpath:test.properties")
@SpringBootTest(classes =
{
        ConfigProperties.class, JwtService.class
})
public class JwtServiceTests
{
    private final AppUser user = new AppUser(3, "user-1", "user1@email.com", null, null, "USER");
    private final String token
        = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyMUBlbWFpbC5jb20iLCJpZCI6MywibmFtZSI6InVzZXItMSIsImV4cCI6MTc2NzAyOTY4N30.vvNwfyD2jSl1San1D6vmf1KhRBqc_z3jdxNqQX5CX-I";

    @Autowired
    private ConfigProperties configProperties;
    @Autowired
    private JwtService jwtService;
    private Integer minutesToExpireToken;

    @Test
    void decode_ShouldReturnDecodedJwt_WhenTokenIsNotExpired()
    {
        minutesToExpireToken = configProperties.jwtExpireTimeInMinutes();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        String token = jwtService.generateAccessToken(user);
        Jwt jwt = jwtService.decode(token);

        assertAll(
            () -> assertThat(jwt.getSubject()).isEqualTo(user.getEmail()),
            () -> assertThat(jwt.getClaimAsString("id")).isEqualTo(user.getId().toString()),
            () -> assertThat(jwt.getClaimAsString("name")).isEqualTo(user.getName()),
            () -> assertThat(jwt.getExpiresAt()).isAfter(now.plusMinutes(minutesToExpireToken - 2).toInstant()),
            () -> assertThat(jwt.getExpiresAt()).isBefore(now.plusMinutes(minutesToExpireToken + 2).toInstant())
        );
    }

    @Test
    void decode_ShouldThrow401_WhenTokenIsExpired()
    {
        assertThrows(JWTVerificationException.class, () -> jwtService.decode(token));
    }

    @Test
    void accessTokenValidation_ShouldReturnUserId_WhenTokenIsNotExpired()
    {
        String token = jwtService.generateAccessToken(user);
        Integer actual = jwtService.validateToken(token);

        assertThat(actual).isEqualTo(user.getId());
    }

    @Test
    void accessTokenValidation_ShouldThrow401_WhenTokenIsExpired()
    {
        assertThrows(JWTVerificationException.class, () -> jwtService.validateToken(token));
    }
}
