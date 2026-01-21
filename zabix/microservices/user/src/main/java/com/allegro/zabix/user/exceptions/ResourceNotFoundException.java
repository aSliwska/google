package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Thrown when resource could not be found.
 */
public class ResourceNotFoundException extends RuntimeException implements ViewableByClient
{
    public ResourceNotFoundException()
    {
        super();
    }

    public ResourceNotFoundException(Throwable t)
    {
        super(t);
    }

    public ResourceNotFoundException(String message, Throwable t)
    {
        super(message, t);
    }

    public ResourceNotFoundException(String message)
    {
        super(message);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.NOT_FOUND;
    }

    public String getResponseBody()
    {
        return "Requested resource is missing.";
    }
}
