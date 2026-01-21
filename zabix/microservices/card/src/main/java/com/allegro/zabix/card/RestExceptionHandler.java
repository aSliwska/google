package com.allegro.zabix.card;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.allegro.zabix.card.exceptions.BadInputException;
import com.allegro.zabix.card.exceptions.ForbiddenException;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.exceptions.ServiceUnavailableException;
import com.allegro.zabix.card.exceptions.UnauthorizedException;
import com.allegro.zabix.card.exceptions.UnreachableResourceException;
import com.allegro.zabix.card.exceptions.ViewableByClient;

import lombok.extern.slf4j.Slf4j;

/**
 * Handles custom exceptions thrown by the REST API.
 */
@Slf4j
@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler
{

    /**
     * Handles exceptions thrown by the REST API - returns an appropriate http
     * status code and message to the client when one is thrown.
     * 
     * @param ex
     *            exception thrown at runtime by the REST API
     * @param request
     * @return response entity with an http status code and message if the
     *         {@link RuntimeException} implements {@link ViewableByClient}, or null
     *         if it doesn't (which leads to the client receiving status code 500)
     */
    @ExceptionHandler(value =
    {
            BadInputException.class, ForbiddenException.class, UnreachableResourceException.class, ResourceNotFoundException.class,
            UnauthorizedException.class, ServiceUnavailableException.class
    })
    protected ResponseEntity<Object> handleConflict(RuntimeException ex, WebRequest request)
    {
        String bodyOfResponse = "An unexpected exception occured. Request description:\n" + request.getDescription(true);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

        if (ex instanceof ViewableByClient e)
        {
            bodyOfResponse = e.getResponseBody();
            httpStatus = e.getHttpStatus();
            log.debug(httpStatus + ": " + bodyOfResponse, ex);
        }
        else
        {
            log.error(httpStatus + ": " + bodyOfResponse, ex);
        }

        return handleExceptionInternal(ex, bodyOfResponse, new HttpHeaders(), httpStatus, request);
    }
}
