package com.allegro.zabix.user.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.utils.CardRemoteService;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.google.gson.Gson;

@WireMockTest(httpPort = 8331)
@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class CardRemoteServiceTests
{
    private AppUser user;

    @Autowired
    private AppUserRepository appUserRepository;
    @Autowired
    private CardRemoteService cardRemoteService;

    @BeforeEach
    void beforeEach()
    {
        user = appUserRepository.save(new AppUser("user-1", "user1@email.com"));
    }

    @AfterEach
    void afterEach()
    {
        appUserRepository.delete(user);
    }

    @Test
    void deleteAllCardsOfAUser_ShouldReturnIdsOfAllDeletedCards_WhenSuccessful(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        List<Integer> deletedCards = List.of(10, 11, 12);
        Gson gson = new Gson();
        String json = gson.toJson(deletedCards);
        stubFor(delete("/api/card?userId=" + user.getId().toString()).willReturn(okJson(json)));

        List<Integer> actual = cardRemoteService.deleteAllCardsOfAUser(user.getId());

        assertThat(actual).containsExactlyInAnyOrderElementsOf(deletedCards);
    }
}
