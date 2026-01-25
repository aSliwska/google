package com.allegro.zabix.card.utils;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.allegro.zabix.card.exceptions.GatewayTimeoutException;

import lombok.extern.slf4j.Slf4j;

/**
 * Communicates with the frog microservice.
 */
@Slf4j
@Component
public class FrogRemoteService
{
    private RestClient frogService;

    private FrogRemoteService(ConfigProperties configProperties)
    {
        String frogServiceUrl = configProperties.microserviceFrogUrl();
        this.frogService = RestClient.create(frogServiceUrl);
    }

    public record GetMaxFrogIdBody(Integer maxFrogId)
    {
    }

    /**
     * Gets the max frog id.
     * 
     * @return max id of frogs
     */
    public Integer getMaxFrogId()
    {
        try
        {
            return frogService.get().uri(uriBuilder -> uriBuilder.path("/api/frog/max-id").build()).retrieve().body(GetMaxFrogIdBody.class)
            .maxFrogId();
        }
        catch (ResourceAccessException e)
        {
            throw new GatewayTimeoutException("Couldn't connect to frog service.");
        }
    }
}
