package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an action is forbidden for a user.
 */
public class ForbiddenException extends RuntimeException implements ViewableByClient
{
    public ForbiddenException()
    {
        super();
    }

    public ForbiddenException(String message)
    {
        super(message);
    }

    public ForbiddenException(String message, Throwable throwable)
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
