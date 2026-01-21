package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when provided input doesn't match necessary parameters.
 */
public class BadInputException extends IllegalArgumentException implements ViewableByClient
{
    public BadInputException()
    {
        super();
    }

    public BadInputException(String message)
    {
        super(message);
    }

    public BadInputException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.BAD_REQUEST;
    }

    public String getResponseBody()
    {
        return "Provided input doesn't match parameters";
    }
}
