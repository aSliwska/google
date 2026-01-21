package com.allegro.zabix.frog.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when resource could not be accessed.
 */
public class UnreachableResourceException extends RuntimeException implements ViewableByClient
{
    public UnreachableResourceException()
    {
        super();
    }

    public UnreachableResourceException(Throwable t)
    {
        super(t);
    }

    public UnreachableResourceException(String message, Throwable t)
    {
        super(message, t);
    }

    public UnreachableResourceException(String message)
    {
        super(message);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.BAD_GATEWAY;
    }

    public String getResponseBody()
    {
        return "A resource could not be accessed.";
    }
}
