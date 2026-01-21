package com.allegro.zabix.frog.config;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import com.allegro.zabix.frog.data.JwtService;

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
     * Permits all GET requests.
     * 
     * Allows only automation and admins to delete all of user's cards at once.
     * 
     * Allows only resource owners and admins to change a resource under an endpoint
     * with a given cardId.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ApplicationContext context) throws Exception
    {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(
                authorize -> authorize.requestMatchers(HttpMethod.GET).permitAll().requestMatchers("/card/{cardId}/**")
                    .access(resourceOwnershipSecurity).requestMatchers(HttpMethod.DELETE, "/card").access(automationSecurity).anyRequest()
                    .authenticated()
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
