package com.allegro.zabix.card.data;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import com.allegro.zabix.card.utils.ConfigProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import lombok.extern.slf4j.Slf4j;

/**
 * Services related to JWT: decoding, validating.
 */
@Service
@Slf4j
public class JwtService implements JwtDecoder
{
    private ConfigProperties configProperties;

    public JwtService(ConfigProperties configProperties)
    {
        this.configProperties = configProperties;
    }

    /**
     * Decodes a jwt.
     * 
     * @param token
     *            to decode
     * @return decoded token with readable expiry date, headers and claims
     * @throws JWTVerificationException
     *             if token is invalid
     */
    public Jwt decode(String token) throws JwtException
    {
        try
        {
            Algorithm algorithm = getSigningAlgorithm();
            DecodedJWT decodedJwt = JWT.require(algorithm).build().verify(token);

            Map<String, Object> headers = new HashMap<>();
            headers.put("alg", decodedJwt.getHeaderClaim("alg"));
            headers.put("typ", decodedJwt.getHeaderClaim("typ"));

            Map<String, Object> claims = new HashMap<>();
            claims.put("id", decodedJwt.getClaim("id").asInt());
            claims.put("name", decodedJwt.getClaim("name").asString());
            claims.put("sub", decodedJwt.getClaim("sub").asString());

            return new Jwt(decodedJwt.getToken(), null, decodedJwt.getExpiresAt().toInstant(), headers, claims);
        }
        catch (JWTVerificationException exception)
        {
            throw new JWTVerificationException("Error while validating token", exception);
        }
    }

    /**
     * Check if token is valid.
     * 
     * @param token
     *            to check
     * @return decoded id of the user if token is valid
     * @throws JWTVerificationException
     *             if token is not valid
     */
    public Integer validateToken(String token)
    {
        try
        {
            Algorithm algorithm = getSigningAlgorithm();
            return JWT.require(algorithm).build().verify(token).getClaim("id").asInt();
        }
        catch (JWTVerificationException exception)
        {
            throw new JWTVerificationException("Error while validating token", exception);
        }
    }

    /**
     * @return jwt signing algorithm created from a jwt secret
     */
    public Algorithm getSigningAlgorithm()
    {
        String jwtSecret = configProperties.jwtSecret();
        return Algorithm.HMAC256(jwtSecret);
    }
}
