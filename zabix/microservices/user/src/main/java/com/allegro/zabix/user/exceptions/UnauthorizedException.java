package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an action is forbidden for a user.
 */
public class UnauthorizedException extends RuntimeException implements ViewableByClient
{
    public UnauthorizedException()
    {
        super();
    }

    public UnauthorizedException(String message)
    {
        super(message);
    }

    public UnauthorizedException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.FORBIDDEN;
    }

    public String getResponseBody()
    {
        return "You don't have access to this action or resource.";
    }
}
