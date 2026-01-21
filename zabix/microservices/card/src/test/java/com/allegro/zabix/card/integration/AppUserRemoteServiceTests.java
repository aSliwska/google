package com.allegro.zabix.card.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.status;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertThrows;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.utils.AppUserRemoteService;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.allegro.zabix.card.utils.AppUserRemoteService.AuthorizationBody;
import com.allegro.zabix.card.utils.AppUserRemoteService.UpdateLastGenerationTimestampBody;
import com.allegro.zabix.card.utils.ConfigProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

@WireMockTest(httpPort = 8332)
@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class AppUserRemoteServiceTests
{
    private Gson gson = new GsonBuilder().registerTypeAdapter(
        OffsetDateTime.class,
        (JsonSerializer<OffsetDateTime>) (src, type, context) -> new JsonPrimitive(DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(src))
    ).create();

    private AppUser user = new AppUser(3, "user-1", "user1@email.com", null, null, "USER");

    @Autowired
    private ConfigProperties configProperties;
    @Autowired
    private AppUserRemoteService appUserRemoteService;

    @Test
    void getUserById_ShouldReturnUserWithId_WhenUserExists(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        String json = gson.toJson(user);
        stubFor(get("/api/user/" + user.getId().toString()).willReturn(okJson(json)));

        AppUser actual = appUserRemoteService.getUserById(user.getId());

        assertThat(actual).isEqualTo(user);
    }

    @Test
    void getUserById_ShouldThrow404_WhenUserDoesntExist(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        stubFor(get("/api/user/" + user.getId().toString()).willReturn(status(404)));

        assertThrows(ResourceNotFoundException.class, () -> appUserRemoteService.getUserById(user.getId()));
    }

    @Test
    void patchLastCardGenerationTime_ShouldReturnUserWithUpdatedTimestamp_WhenUserExists(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        OffsetDateTime timestamp = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);
        AppUser updatedUser
            = new AppUser(user.getId(), user.getName(), user.getEmail(), timestamp, user.getLastVoteTime(), user.getUserRole());
        String json = gson.toJson(updatedUser);
        String body = gson.toJson(new UpdateLastGenerationTimestampBody(timestamp.toString()));

        String jwt = generateAccessToken(user, timestamp.plusMinutes(30).toInstant());
        String returnedJwt = gson.toJson(new AuthorizationBody(jwt, user));

        stubFor(post("/api/user/login").willReturn(okJson(returnedJwt)));

        stubFor(
            patch("/api/user/" + user.getId().toString() + "/cardGenerationTime").withRequestBody(equalToJson(body))
                .willReturn(okJson(json))
        );

        AppUser actual = appUserRemoteService.patchLastCardGenerationTime(user.getId(), timestamp);

        assertThat(actual).isEqualTo(updatedUser);
    }

    @Test
    void patchLastCardGenerationTime_ShouldThrow404_WhenUserDoesntExist(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        OffsetDateTime timestamp = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);
        String body = gson.toJson(new UpdateLastGenerationTimestampBody(timestamp.toString()));

        String jwt = generateAccessToken(user, timestamp.plusMinutes(30).toInstant());
        String returnedJwt = gson.toJson(new AuthorizationBody(jwt, user));

        stubFor(post("/api/user/login").willReturn(okJson(returnedJwt)));
        stubFor(
            patch("/api/user/" + user.getId().toString() + "/cardGenerationTime").withRequestBody(equalToJson(body)).willReturn(status(404))
        );

        assertThrows(ResourceNotFoundException.class, () -> appUserRemoteService.patchLastCardGenerationTime(user.getId(), timestamp));
    }

    private String generateAccessToken(AppUser user, Instant expirationTime)
    {
        Algorithm algorithm = Algorithm.HMAC256(configProperties.jwtSecret());

        return JWT.create().withSubject(user.getEmail()).withClaim("id", user.getId()).withClaim("name", user.getName())
            .withExpiresAt(expirationTime).sign(algorithm);
    }
}
