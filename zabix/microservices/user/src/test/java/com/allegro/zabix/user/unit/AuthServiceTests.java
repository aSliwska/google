package com.allegro.zabix.user.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.allegro.zabix.user.data.auth.AuthService;
import com.allegro.zabix.user.data.auth.Credentials;
import com.allegro.zabix.user.data.auth.CredentialsRepository;
import com.allegro.zabix.user.data.auth.JwtService;
import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.exceptions.ResourceNotFoundException;
import com.allegro.zabix.user.exceptions.UnauthorizedException;

public class AuthServiceTests
{
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private CredentialsRepository credentialsRepository;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AutoCloseable closeable;
    private MockedStatic<PasswordEncoderFactories> passwordEncoderFactoriesMockedStatic;
    private PasswordEncoder encoder;

    private final Integer id = 10;
    private final String email = "test@example.com";
    private final AppUser user = new AppUser(id, "testUser", email, null, null, "USER");

    @BeforeEach
    void beforeEach()
    {
        closeable = MockitoAnnotations.openMocks(this);

        encoder = mock(PasswordEncoder.class);
        passwordEncoderFactoriesMockedStatic = mockStatic(PasswordEncoderFactories.class);
        passwordEncoderFactoriesMockedStatic.when(PasswordEncoderFactories::createDelegatingPasswordEncoder).thenReturn(encoder);
    }

    @AfterEach
    void afterEach() throws Exception
    {
        passwordEncoderFactoriesMockedStatic.close();
        closeable.close();
    }

    @Test
    void login_ShouldReturnJwt_WhenUserWithEmailExistsAndHasAPasswordSetAndGivenPasswordMatchesTheOneInDatabase()
    {
        String plaintextPassword = "password";
        String encodedPassword = "hashedPassword";
        String token = "mock-jwt";
        Credentials credentials = new Credentials(id, encodedPassword);

        given(encoder.matches(plaintextPassword, encodedPassword)).willReturn(true);

        given(appUserRepository.findByEmail(email)).willReturn(user);
        given(credentialsRepository.findById(id)).willReturn(Optional.of(credentials));
        given(jwtService.generateAccessToken(user)).willReturn(token);

        String result = authService.login(email, plaintextPassword);

        assertThat(result).isEqualTo(token);
    }

    @Test
    void login_ShouldThrow404_WhenUserWithEmailDoesntExist()
    {
        String email = "missing@email.com";
        given(appUserRepository.findByEmail(email)).willReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> authService.login(email, "password"));
    }

    @Test
    void login_ShouldThrow404_WhenUserDoesntHaveAPasswordSet()
    {
        given(appUserRepository.findByEmail(email)).willReturn(user);
        given(credentialsRepository.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.login(email, "password"));
    }

    @Test
    void login_ShouldThrow401_WhenGivenPasswordDoesntMatchTheOneInDatabase()
    {
        String wrongPlaintextPassword = "wrongPassword";
        String encodedPassword = "encodedPassword";
        Credentials credentials = new Credentials(id, encodedPassword);

        given(encoder.matches(wrongPlaintextPassword, encodedPassword)).willReturn(false);
        given(appUserRepository.findByEmail(email)).willReturn(user);
        given(credentialsRepository.findById(id)).willReturn(Optional.of(credentials));

        assertThrows(UnauthorizedException.class, () -> authService.login(email, wrongPlaintextPassword));
    }

    @Test
    void encodePassword_ShouldReturnEncodedPassword_Always()
    {
        String plaintextPassword = "password";
        String encodedPassword = "encodedPassword";

        given(encoder.encode(plaintextPassword)).willReturn(encodedPassword);

        String result = AuthService.encodePassword(plaintextPassword);

        assertThat(result).isEqualTo(encodedPassword);
    }
}
