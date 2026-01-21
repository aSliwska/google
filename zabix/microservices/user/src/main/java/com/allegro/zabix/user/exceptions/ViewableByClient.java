package com.allegro.zabix.user.exceptions;

import org.springframework.http.HttpStatus;

/**
 * Implemented by all custom RuntimeExceptions that can be thrown when executing
 * a REST endpoint. Lets RestExceptionHandler access custom HttpStatus and body
 * of the response.
 */
public interface ViewableByClient
{
    /**
     * @return http status code that the client should see
     */
    public HttpStatus getHttpStatus();

    /**
     * @return message contained in the response body that the client should see
     */
    public String getResponseBody();
}
