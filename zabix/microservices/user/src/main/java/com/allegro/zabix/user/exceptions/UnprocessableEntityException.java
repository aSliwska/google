package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when input is correctly formatted but forbidden.
 */
public class UnprocessableEntityException extends RuntimeException implements ViewableByClient
{
    public UnprocessableEntityException()
    {
        super();
    }

    public UnprocessableEntityException(String message)
    {
        super(message);
    }

    public UnprocessableEntityException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }

    public String getResponseBody()
    {
        return "Forbidden input.";
    }
}
