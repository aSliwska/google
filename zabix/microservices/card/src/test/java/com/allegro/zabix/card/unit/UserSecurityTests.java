package com.allegro.zabix.card.unit;

import static org.mockito.Mockito.mock;

import java.time.OffsetDateTime;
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

import com.allegro.zabix.card.config.UserSecurity;
import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.data.Card;
import com.allegro.zabix.card.data.CardRepository;
import com.allegro.zabix.card.data.AppUser.UserRole;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.utils.AppUserRemoteService;

@ExtendWith(MockitoExtension.class)
public class UserSecurityTests
{
    @Mock
    private AppUserRemoteService appUserRemoteServiceMock;
    @Mock
    private CardRepository cardRepositoryMock;

    @InjectMocks
    private UserSecurity userSecurity;

    private Authentication authenticationMock;
    private Jwt jwtMock;
    private AppUser appUserMock;

    private static final OffsetDateTime timestamp = OffsetDateTime.parse("2025-12-20T12:34:55Z");
    private static final Integer userId = 100;
    private static final String userIdString = "100";
    private static final Integer cardId = 5;
    private static final String cardIdString = "5";
    private static final Card card = new Card(99, userId, timestamp);
    private static final Card someoneElsesCard = new Card(99, 101, timestamp);

    @BeforeEach
    void beforeEach()
    {
        authenticationMock = mock(Authentication.class);
        jwtMock = mock(Jwt.class);
        appUserMock = mock(AppUser.class);
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnTrue_WhenUsersIdIsTheSameAsTheResourceOwnerId()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(cardRepositoryMock.findById(cardId)).willReturn(Optional.of(card));

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnTrue_WhenUserIsAnAdmin()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(cardRepositoryMock.findById(cardId)).willReturn(Optional.of(someoneElsesCard));
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(appUserMock);
        given(appUserMock.getUserRole()).willReturn(UserRole.ADMIN.name());

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isTrue();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsUnauthenticated()
    {
        given(authenticationMock.isAuthenticated()).willReturn(false);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsNotAnAdminAndDoesntOwnTheResource()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(cardRepositoryMock.findById(cardId)).willReturn(Optional.of(someoneElsesCard));
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(appUserMock);
        given(appUserMock.getUserRole()).willReturn("USER");

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenCredentialsAreNotJwt()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(null);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIdIsNotNumeric()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn("invalid-id");

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenCardIdIsNotNumeric()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, "invalid-id");

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenUserIsNotInDatabase()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(cardRepositoryMock.findById(cardId)).willReturn(Optional.of(someoneElsesCard));
        given(appUserRemoteServiceMock.getUserById(userId)).willThrow(ResourceNotFoundException.class);

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }

    @Test
    void isUserAdminOrOwnerOfResource_ShouldReturnFalse_WhenCardIsNotInDatabase()
    {
        given(authenticationMock.isAuthenticated()).willReturn(true);
        given(authenticationMock.getCredentials()).willReturn(jwtMock);
        given(jwtMock.getClaimAsString("id")).willReturn(userIdString);
        given(cardRepositoryMock.findById(cardId)).willReturn(Optional.empty());

        boolean result = userSecurity.isUserAdminOrOwnerOfResource(authenticationMock, cardIdString);

        assertThat(result).isFalse();
    }
}
