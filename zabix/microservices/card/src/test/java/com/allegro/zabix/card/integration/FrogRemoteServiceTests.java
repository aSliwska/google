package com.allegro.zabix.card.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

import com.allegro.zabix.card.utils.FrogRemoteService;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.google.gson.Gson;

@WireMockTest(httpPort = 8332)
@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class FrogRemoteServiceTests
{
    @Autowired
    private FrogRemoteService frogRemoteService;

    private record GetMaxFrogIdBody(Integer maxFrogId)
    {
    }

    @Test
    void getMaxFrogId_ShouldReturnMaxFrogId_WhenOk(WireMockRuntimeInfo wiremockRuntimeInfo)
    {
        Gson gson = new Gson();
        String json = gson.toJson(new GetMaxFrogIdBody(99));
        stubFor(get("/api/frog/max-id").willReturn(okJson(json)));

        Integer actual = frogRemoteService.getMaxFrogId();

        assertThat(actual).isEqualTo(99);
    }

}
