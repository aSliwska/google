package com.allegro.zabix.user.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.allegro.zabix.user.exceptions.BadInputException;

import lombok.extern.slf4j.Slf4j;

/**
 * Common operations on data.
 */
@Slf4j
public class DataUtils
{
    public record UserLoginCredentials(String email, String password)
    {
    }

    /**
     * Decodes a basic Base64-encoded token into a username and password.
     * 
     * @param token
     *            basic Base64-encoded token
     * @return a username and a password
     * @throws BadInputException
     *             when token is not a valid Base64 encoded string
     */
    public static UserLoginCredentials decodeLoginCredentials(String token)
    {
        String decoded;
        try
        {
            decoded = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
        }
        catch (IllegalArgumentException e)
        {
            throw new BadInputException("Credentials token is not a valid Base64 string.");
        }

        Integer colonIndex = decoded.indexOf(":");
        if (colonIndex == -1)
        {
            throw new BadInputException("Credentials token should contain a username and password separated by a colon.");
        }

        String name = decoded.substring(0, colonIndex);
        String password = decoded.substring(colonIndex + 1);
        return new UserLoginCredentials(name, password);
    }

    private DataUtils()
    {
    }
}
