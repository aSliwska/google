package com.allegro.zabix.user.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import com.allegro.zabix.user.data.auth.JwtService;

/**
 * Security config.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig
{
    private JwtService jwtService;
    private UserSecurity resourceOwnershipSecurity;
    private AutomationSecurity automationSecurity;

    public SecurityConfig(JwtService jwtService, UserSecurity resourceOwnershipSecurity, AutomationSecurity automationSecurity)
    {
        this.jwtService = jwtService;
        this.resourceOwnershipSecurity = resourceOwnershipSecurity;
        this.automationSecurity = automationSecurity;
    }

    /**
     * Configures the security of endpoints.
     * 
     * Permits all: registration, login and GET requests. Login credentials are
     * checked by the endpoint itself.
     * 
     * Allows only automation and admins to change timestamps related to timers.
     * 
     * Allows only resource owners and admins to change a resource under an endpoint
     * with a given userId (other than timestamps).
     */
    @Bean
    public SecurityFilterChain securityFilterChainJwt(HttpSecurity http, ApplicationContext context) throws Exception
    {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(
                authorize -> authorize.requestMatchers(HttpMethod.POST, "/user/login").permitAll().requestMatchers(HttpMethod.POST, "/user")
                    .permitAll().requestMatchers(HttpMethod.GET).permitAll()
                    .requestMatchers(HttpMethod.PATCH, "/user/{userId}/cardGenerationTime").access(automationSecurity)
                    .requestMatchers(HttpMethod.PATCH, "/user/{userId}/voteTime").access(automationSecurity)
                    .requestMatchers("/user/{userId}/**").access(resourceOwnershipSecurity).anyRequest().authenticated()
            ).oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }

    /**
     * Sets a custom JWT decoder.
     */
    public JwtDecoder jwtDecoder()
    {
        return jwtService;
    }
}
