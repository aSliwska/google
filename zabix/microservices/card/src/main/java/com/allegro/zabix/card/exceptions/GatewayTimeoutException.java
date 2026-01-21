package com.allegro.zabix.card.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when microservices couldn't connect before a timeout.
 */
public class GatewayTimeoutException extends RuntimeException implements ViewableByClient
{
    public GatewayTimeoutException()
    {
        super();
    }

    public GatewayTimeoutException(String message)
    {
        super(message);
    }

    public GatewayTimeoutException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.GATEWAY_TIMEOUT;
    }

    public String getResponseBody()
    {
        return "Couldn't connect to a service.";
    }
}
