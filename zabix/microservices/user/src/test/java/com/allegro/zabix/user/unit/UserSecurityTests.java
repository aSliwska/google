package com.allegro.zabix.user.unit;

import static org.mockito.Mockito.mock;

import java.util.Optional;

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

import com.allegro.zabix.user.config.UserSecurity;
import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUser.UserRole;
import com.allegro.zabix.user.data.user.AppUserRepository;

@ExtendWith(MockitoExtension.class)
public class UserSecurityTests
{
    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private UserSecurity userSecurity;

    private Authentication authentication;
    private Jwt jwt;
    private AppUser appUser;
    private static final Integer userId = 100;
    private static final String userIdString = "100";
    private static final String otherUserIdString = "101";

    @BeforeEach
    void beforeEach()
    {
        authentication = mock(Authentication.class);
        jwt = mock(Jwt.class);
        appUser = mock(AppUser.class);
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnTrue_WhenUsersIdIsTheSameAsTheResourceOwnerId()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn(userIdString);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, userIdString);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnTrue_WhenUserIsAnAdmin()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn(userIdString);
        given(appUserRepository.findById(userId)).willReturn(Optional.of(appUser));
        given(appUser.getUserRole()).willReturn(UserRole.ADMIN.name());

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, otherUserIdString);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsUnauthenticated()
    {
        given(authentication.isAuthenticated()).willReturn(false);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, userIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsNotAnAdminAndDoesntOwnTheResource()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn(userIdString);

        given(appUserRepository.findById(userId)).willReturn(Optional.of(appUser));
        given(appUser.getUserRole()).willReturn("USER");

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, otherUserIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenCredentialsAreNotJwt()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(null);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, userIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIdIsNotNumeric()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn("invalid-id");

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, userIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenOwnerIdIsNotNumeric()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn(userIdString);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, "invalid-id");

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsNotInDatabase()
    {
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getCredentials()).willReturn(jwt);
        given(jwt.getClaimAsString("id")).willReturn(userIdString);
        given(appUserRepository.findById(userId)).willReturn(Optional.empty());

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authentication, otherUserIdString);

        assertThat(result).isFalse();
    }
}
