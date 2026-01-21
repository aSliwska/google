package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when input is correctly formatted but forbidden.
 */
public class ConflictException extends RuntimeException implements ViewableByClient
{
    public ConflictException()
    {
        super();
    }

    public ConflictException(String message)
    {
        super(message);
    }

    public ConflictException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.CONFLICT;
    }

    public String getResponseBody()
    {
        return "Conflict.";
    }
}
