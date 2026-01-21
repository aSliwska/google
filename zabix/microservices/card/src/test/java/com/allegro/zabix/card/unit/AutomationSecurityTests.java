package com.allegro.zabix.card.unit;

import static org.mockito.Mockito.mock;
import static org.mockito.BDDMockito.given;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import com.allegro.zabix.card.config.AutomationSecurity;
import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.data.AppUser.UserRole;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.utils.AppUserRemoteService;

@ExtendWith(MockitoExtension.class)
public class AutomationSecurityTests
{
    @Mock
    private AppUserRemoteService appUserRemoteServiceMock;

    @InjectMocks
    private AutomationSecurity automationSecurity;

    private Authentication authenticationMock;
    private Jwt jwtMock;
    private AppUser appUserMock;
    private static final Integer userId = 100;
    private static final String userIdString = "100";

    @BeforeEach
    void beforeEach()
    {
        authenticationMock = mock(Authentication.class);
        jwtMock = mock(Jwt.class);
        appUserMock = mock(AppUser.class);
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnTrue_WhenUserIsAnAutomation()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);

        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(appUserMock);
        given(appUserMock.getUserRole()).willReturn(UserRole.AUTOMATION.name());

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnTrue_WhenUserIsAnAdmin()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);

        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(appUserMock);
        given(appUserMock.getUserRole()).willReturn(UserRole.ADMIN.name());

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnFalse_WhenUserIsUnauthenticated()
    {
        given(authenticationMock.isAuthenticated()).willReturn(false);

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnFalse_WhenUserIsNeitherAnAdminOrAutomation()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);

        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(appUserMock);
        given(appUserMock.getUserRole()).willReturn("USER");

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnFalse_WhenCredentialsAreNotJwt()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(null);

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnFalse_WhenUserIdIsNotNumeric()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn("invalid-id");

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAutomationOrAdmin_ShouldReturnFalse_WhenUserIsNotInDatabase()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(appUserRemoteServiceMock.getUserById(userId)).willThrow(ResourceNotFoundException.class);

        boolean result = automationSecurity.isUserAutomationOrAdmin(authenticationMock);

        assertThat(result).isFalse();
    }
}
