package com.allegro.zabix.card.utils;

import java.time.OffsetDateTime;
import java.util.Base64;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestHeadersSpec;
import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.exceptions.GatewayTimeoutException;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.exceptions.UnauthorizedException;

import lombok.extern.slf4j.Slf4j;

/**
 * Communicates with the user microservice.
 */
@Slf4j
@Component
public class AppUserRemoteService
{
    private ConfigProperties configProperties;
    private RestClient userService;
    private String accessToken;
    private String automationEmail;

    private AppUserRemoteService(ConfigProperties configProperties)
    {
        this.configProperties = configProperties;
        String userServiceUrl = configProperties.microserviceUserUrl();
        this.userService = RestClient.create(userServiceUrl);
        this.automationEmail = configProperties.automationEmail();
    }

    /**
     * @param userId
     *            id of the user to fetch
     * @return user with given id
     */
    public AppUser getUserById(Integer userId)
    {
        try
        {
            return userService.get().uri(uriBuilder -> uriBuilder.path("/api/user/{userId}").build(userId)).retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new ResourceNotFoundException("User with given ID doesn't exist.");
                }).body(AppUser.class);
        }
        catch (ResourceAccessException e)
        {
            throw new GatewayTimeoutException("Couldn't connect to user service.");
        }
    }

    public record UpdateLastGenerationTimestampBody(String newTime)
    {
    }

    /**
     * Updates last card generation timestamp.
     * 
     * @param userId
     *            id of the user whose last card generation timestamp should be
     *            changed
     * @param time
     *            new card generation timestamp
     * @return updated user
     */
    public AppUser patchLastCardGenerationTime(Integer userId, OffsetDateTime time)
    {
        UpdateLastGenerationTimestampBody requestBody = new UpdateLastGenerationTimestampBody(time.toString());

        RequestHeadersSpec<?> call = userService.patch()
            .uri(uriBuilder -> uriBuilder.path("/api/user/{userId}/cardGenerationTime").build(userId)).body(requestBody);

        try
        {
            return performAuthRequest(call, AppUser.class, "User with given ID doesn't exist.");
        }
        catch (ResourceAccessException e)
        {
            throw new GatewayTimeoutException("Couldn't connect to user service.");
        }
    }

    public record AuthorizationBody(String jwt, AppUser user)
    {
    }

    /**
     * Sends an authorized request. If the JWT is expired, logs in to receive a new
     * one and tries again.
     * 
     * @param <T>
     *            body response type
     * @param requestSpec
     *            request specification / definition
     * @param objectClass
     *            body response class
     * @param messageOnNotFound
     *            error message to display on 404
     * @return parsed response's body into the specified class
     */
    private <T> T performAuthRequest(RequestHeadersSpec<?> requestSpec, Class<T> objectClass, String messageOnNotFound)
    {
        T object = null;
        boolean jwtExpired = false;

        if (accessToken != null)
        {
            try
            {
                object = requestSpec.header("Authorization", "Bearer " + accessToken).retrieve()
                    .onStatus(status -> status.value() == 401, (request, response) -> {
                        throw new UnauthorizedException();
                    }).onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new ResourceNotFoundException(messageOnNotFound);
                    }).body(objectClass);
            }
            catch (UnauthorizedException e)
            {
                jwtExpired = true;
            }
        }
        else
        {
            jwtExpired = true;
        }

        if (jwtExpired)
        {
            String automationPassword = configProperties.automationPassword();
            String credentialsToken = encodeLoginCredentials(automationEmail, automationPassword);

            AuthorizationBody authorizationBody = userService.post().uri(uriBuilder -> uriBuilder.path("/api/user/login").build())
                .header("Authorization", "Basic " + credentialsToken).retrieve().body(AuthorizationBody.class);

            accessToken = authorizationBody.jwt();

            object = requestSpec.header("Authorization", "Bearer " + accessToken).retrieve()
                .onStatus(status -> status.value() == 401, (request, response) -> {
                    throw new UnauthorizedException(response.toString());
                }).onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new ResourceNotFoundException(messageOnNotFound);
                }).body(objectClass);
        }

        return object;
    }

    /**
     * Encodes login credentials into a Base64 token.
     * 
     * @param email
     *            email/username used to login
     * @param password
     *            used to login
     * @return Base64-encoded login credentials
     */
    private String encodeLoginCredentials(String email, String password)
    {
        return Base64.getEncoder().encodeToString((email + ":" + password).getBytes());
    }
}
