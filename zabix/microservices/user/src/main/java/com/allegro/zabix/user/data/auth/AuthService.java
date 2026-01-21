package com.allegro.zabix.user.data.auth;

import java.util.Optional;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.exceptions.ResourceNotFoundException;
import com.allegro.zabix.user.exceptions.UnauthorizedException;

/**
 * Provides login services, encodes and validates passwords.
 */
@Service
public class AuthService
{
    private AppUserRepository appUserRepository;
    private CredentialsRepository credentialsRepository;
    private JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, CredentialsRepository credentialsRepository, JwtService jwtService)
    {
        this.appUserRepository = appUserRepository;
        this.credentialsRepository = credentialsRepository;
        this.jwtService = jwtService;
    }

    /**
     * Logs a user in by generating a JWT after verifying their credentials.
     * 
     * @param email
     *            of the user that is logging in
     * @param password
     *            of the user that is logging in (plaintext)
     * @return new JWT to use to authenticate with the system
     */
    public String login(String email, String password)
    {
        AppUser user = appUserRepository.findByEmail(email);

        if (user == null)
        {
            throw new ResourceNotFoundException("User with given email doesn't exist.");
        }

        Optional<Credentials> credentials = credentialsRepository.findById(user.getId());

        if (!credentials.isPresent())
        {
            throw new ResourceNotFoundException("User doesn't have a password set.");
        }

        if (!doPasswordsMatch(password, credentials.get().getHashedPassword()))
        {
            throw new UnauthorizedException("Wrong email or password.");
        }

        return jwtService.generateAccessToken(user);
    }

    /**
     * Encodes a password.
     * 
     * @param plaintextPassword
     *            password in plaintext to encode
     * @return encoded password
     */
    public static String encodePassword(String plaintextPassword)
    {
        PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return passwordEncoder.encode(plaintextPassword);
    }

    /**
     * Checks if passwords match after encoding.
     * 
     * @param plaintextPassword
     *            plaintext password to encode
     * @param encodedPassword
     *            encoded password to compare to the plaintext one after encoding
     * @return true if passwords are the same after encoding the one in plaintext
     */
    private boolean doPasswordsMatch(String plaintextPassword, String encodedPassword)
    {
        PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return passwordEncoder.matches(plaintextPassword, encodedPassword);
    }
}
