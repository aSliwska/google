package com.allegro.zabix.frog.exceptions;

import org.springframework.http.HttpStatus;

public class ServiceUnavailableException extends RuntimeException implements ViewableByClient
{
    public ServiceUnavailableException()
    {
        super();
    }

    public ServiceUnavailableException(String message)
    {
        super(message);
    }

    public ServiceUnavailableException(String message, Throwable throwable)
    {
        super(message, throwable);
    }

    public HttpStatus getHttpStatus()
    {
        return HttpStatus.SERVICE_UNAVAILABLE;
    }

    public String getResponseBody()
    {
        return "The service is currently unavailable. Please try again later.";
    }
}
