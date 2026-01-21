package com.allegro.zabix.card.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an action is repeated too many times in a given timeframe.
 */
public class TooManyRequestsException extends RuntimeException implements ViewableByClient
{
    public TooManyRequestsException()
    {
        super();
    }

    public TooManyRequestsException(String message)
    {
        super(message);
    }

    public TooManyRequestsException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.TOO_MANY_REQUESTS;
    }

    public String getResponseBody()
    {
        return "Too many requests, try again later.";
    }
}
