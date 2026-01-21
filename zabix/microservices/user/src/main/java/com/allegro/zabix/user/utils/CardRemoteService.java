package com.allegro.zabix.user.utils;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestHeadersSpec;

import com.allegro.zabix.user.data.auth.JwtService;
import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.exceptions.GatewayTimeoutException;
import com.auth0.jwt.exceptions.JWTVerificationException;

import lombok.extern.slf4j.Slf4j;

/**
 * Communicates with the user microservice.
 */
@Slf4j
@Component
public class CardRemoteService
{
    private RestClient cardService;
    private String accessToken;
    private JwtService jwtService;
    private AppUserRepository appUserRepository;
    private final Integer automationId;

    private CardRemoteService(ConfigProperties configProperties, JwtService jwtService, AppUserRepository appUserRepository)
    {
        String cardServiceUrl = configProperties.microserviceCardUrl();
        this.cardService = RestClient.create(cardServiceUrl);
        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
        this.automationId = configProperties.automationId();
    }

    /**
     * Deletes all cards of a user.
     * 
     * @param userId
     *            id of a user whose cards should be deleted
     * @return ids of all the deleted cards
     */
    public List<Integer> deleteAllCardsOfAUser(Integer userId)
    {
        RequestHeadersSpec<?> call
            = cardService.delete().uri(uriBuilder -> uriBuilder.path("/api/card").queryParam("userId", userId).build());
        return List.of(performAuthRequest(call, Integer[].class));
    }

    /**
     * Sends an authorized request. If the JWT is expired, generates a new one
     * first.
     * 
     * @param <T>
     *            body response type
     * @param requestSpec
     *            request specification / definition
     * @param objectClass
     *            body response class
     * @return parsed response's body into the specified class
     */
    private <T> T performAuthRequest(RequestHeadersSpec<?> requestSpec, Class<T> objectClass)
    {
        boolean jwtExpired = accessToken == null;

        try
        {
            jwtService.validateToken(accessToken);
        }
        catch (JWTVerificationException e)
        {
            jwtExpired = true;
        }

        if (jwtExpired)
        {
            AppUser automationUser = appUserRepository.findById(automationId).get();
            accessToken = jwtService.generateAccessToken(automationUser);
        }

        try
        {
            return requestSpec.header("Authorization", "Bearer " + accessToken).retrieve()
                .onStatus(status -> status.value() == 401, (request, response) -> {
                    throw new RuntimeException(response.toString());
                }).body(objectClass);
        }
        catch (ResourceAccessException e)
        {
            throw new GatewayTimeoutException("Couldn't connect to service.");
        }
    }
}
