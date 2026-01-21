package com.allegro.zabix.user.unit;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;

import com.allegro.zabix.user.data.auth.AuthService;
import com.allegro.zabix.user.data.auth.Credentials;
import com.allegro.zabix.user.data.auth.CredentialsRepository;
import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.data.user.AppUserService;
import com.allegro.zabix.user.exceptions.ConflictException;
import com.allegro.zabix.user.exceptions.ResourceNotFoundException;
import com.allegro.zabix.user.exceptions.UnprocessableEntityException;
import com.allegro.zabix.user.utils.CardRemoteService;
import com.allegro.zabix.user.utils.ConfigProperties;

public class AppUserServiceTests
{
    private static final Integer automationId = 1;
    private static final String automationName = "System";
    private static final String automationEmail = "zabixsystem@gmail.com";
    private static final String automationPassword = "12341234";
    private static final String automationPasswordEncoded = "e12341234";
    private static final String automationRole = "AUTOMATION";
    private static final Integer adminId = 2;
    private static final String adminName = "admin";
    private static final String adminEmail = "zabixadmin@gmail.com";
    private static final String adminPassword = "43214321";
    private static final String adminPasswordEncoded = "e43214321";
    private static final String adminRole = "ADMIN";
    private static final String userRole = "USER";
    private static final Integer pageSize = 2;
    private static final AppUser user1 = new AppUser(3, "user-1", "user1@email.com", null, null, "USER");
    private static final AppUser user2 = new AppUser(4, "user-2", "user2@email.com", null, null, "USER");
    private static final OffsetDateTime timestamp = OffsetDateTime.parse("2025-12-20T12:34:55Z");

    private AutoCloseable mocks;
    @Mock
    private ConfigProperties configPropertiesMock;
    @Mock
    private AppUserRepository appUserRepositoryMock;
    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplateMock;
    @Mock
    private CredentialsRepository credentialsRepositoryMock;
    @Mock
    private CardRemoteService cardRemoteServiceMock;

    private MockedStatic<AuthService> authServiceMock;

    private AppUserService appUserService;

    @BeforeEach
    void beforeEach()
    {
        mocks = MockitoAnnotations.openMocks(this);
        authServiceMock = Mockito.mockStatic(AuthService.class);

        given(configPropertiesMock.automationId()).willReturn(automationId);
        given(configPropertiesMock.automationName()).willReturn(automationName);
        given(configPropertiesMock.automationEmail()).willReturn(automationEmail);
        given(configPropertiesMock.automationPassword()).willReturn(automationPassword);
        given(configPropertiesMock.adminId()).willReturn(adminId);
        given(configPropertiesMock.adminName()).willReturn(adminName);
        given(configPropertiesMock.adminEmail()).willReturn(adminEmail);
        given(configPropertiesMock.adminPassword()).willReturn(adminPassword);
        given(configPropertiesMock.pageSize()).willReturn(pageSize);

        appUserService = new AppUserService(
            appUserRepositoryMock, credentialsRepositoryMock, jdbcAggregateTemplateMock, configPropertiesMock, cardRemoteServiceMock
        );
    }

    @AfterEach
    void afterEach() throws Exception
    {
        mocks.close();
        authServiceMock.close();
    }

    static Stream<Arguments> defaultServiceUserCreationParameters()
    {
        return Stream.of(
            Arguments
                .of(automationName, automationEmail, automationId, automationRole, automationPasswordEncoded, automationPassword, adminId),
            Arguments.of(adminName, adminEmail, adminId, adminRole, adminPasswordEncoded, adminPassword, automationId)
        );
    }

    @MethodSource("defaultServiceUserCreationParameters")
    @ParameterizedTest
    void onStartup_ShouldCreateServiceUser_WhenItsNotInDatabase(
        String name, String email, Integer id, String role, String passwordEncoded, String password, Integer otherId
    )
    {
        AppUser appUser1 = new AppUser(name, email);
        AppUser appUser2 = new AppUser(id, name, email, null, null, userRole);
        AppUser appUser3 = new AppUser(id, name, email, null, null, role);
        Credentials credentials = new Credentials(id, passwordEncoded);

        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());
        given(appUserRepositoryMock.existsByEmail(email)).willReturn(false);
        given(appUserRepositoryMock.save(appUser1)).willReturn(appUser2);
        given(AuthService.encodePassword(password)).willReturn(passwordEncoded);
        given(appUserRepositoryMock.findById(otherId)).willReturn(Optional.of(new AppUser("foo", "bar")));

        appUserService.onStartup();

        assertAll(() -> verify(appUserRepositoryMock).save(appUser3), () -> verify(jdbcAggregateTemplateMock).insert(credentials));
    }

    @Test
    void onStartup_ShouldNotCreateServiceUsers_WhenTheyAreInDatabase()
    {
        given(appUserRepositoryMock.findById(automationId)).willReturn(Optional.of(new AppUser("foo1", "bar1")));
        given(appUserRepositoryMock.findById(adminId)).willReturn(Optional.of(new AppUser("foo2", "bar2")));

        appUserService.onStartup();

        assertAll(() -> verify(appUserRepositoryMock, never()).save(any()), () -> verify(jdbcAggregateTemplateMock, never()).insert(any()));
    }

    @Test
    void getUsers_ShouldReturnAPageOfUnfilteredUsers_WhenNameSubstringIsNull()
    {
        List<AppUser> expected = List.of(user1, user2);

        given(appUserRepositoryMock.findByNameContaining("%%", pageSize, 0)).willReturn(expected);

        List<AppUser> actual = appUserService.getUsers(0, null);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void getUsers_ShouldFilterUsersByNameCaseInsensitive_WhenNameSubstringIsNotNull()
    {
        List<AppUser> expected = List.of(user2);

        given(appUserRepositoryMock.findByNameContaining("%r-2%", pageSize, 0)).willReturn(expected);

        List<AppUser> actual = appUserService.getUsers(0, "R-2");

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void getUserByEmail_ShouldReturnUser_WhenUserWithExactEmailExists()
    {
        String email = user1.getEmail();

        given(appUserRepositoryMock.findByEmail(email)).willReturn(user1);

        AppUser actual = appUserService.getUserByEmail(email);

        assertThat(actual).isEqualTo(user1);
    }

    @Test
    void getUserByEmail_ShouldThrow404_WhenUserWithExactEmailDoesntExists()
    {
        String email = "example@mail.com";

        given(appUserRepositoryMock.findByEmail(email)).willReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> appUserService.getUserByEmail(email));
    }

    @Test
    void getUserById_ShouldReturnUserWithGivenId_WhenUserWithThatIdExists()
    {
        Integer id = user1.getId();
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(user1));

        AppUser actual = appUserService.getUserById(id);

        assertThat(actual).isEqualTo(user1);
    }

    @Test
    void getUserById_ShouldThrow404_WhenUserWithGivenIdDoesntExist()
    {
        Integer id = 10;
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appUserService.getUserById(id));
    }

    @Test
    void changeUsername_ShouldSaveNewUsername_WhenUsernameIsValidAndUserExists()
    {
        Integer id = 10;
        String newName = "newName";
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser changedUser = new AppUser(id, newName, "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));

        appUserService.changeUsername(id, newName);

        verify(appUserRepositoryMock).save(changedUser);
    }

    @Test
    void changeUsername_ShouldReturnUserWithUpdatedUsername_WhenUsernameIsValidAndUserExists()
    {
        Integer id = 10;
        String newName = "newName";
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser changedUser = new AppUser(id, newName, "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));
        given(appUserRepositoryMock.save(changedUser)).willReturn(changedUser);

        AppUser actual = appUserService.changeUsername(id, newName);

        assertThat(actual.getName()).isEqualTo(newName);
    }

    @Test
    void changeUsername_ShouldThrow422_WhenNewNameIsBlank()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.changeUsername(10, " "));
    }

    @Test
    void changeUsername_ShouldThrow422_WhenNewNameIsNull()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.changeUsername(10, null));

    }

    @Test
    void changeUsername_ShouldThrow404_WhenUserWithGivenIdDoesntExist()
    {
        Integer id = 10;
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appUserService.changeUsername(id, "newName"));
    }

    @Test
    void updateLastGenerationTimestamp_ShouldSaveUserWithNewTimestamp_WhenUserWithIdExists()
    {
        Integer id = 10;
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser updatedUser = new AppUser(id, "name", "email", timestamp, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));

        appUserService.updateLastGenerationTimestamp(id, timestamp);

        verify(appUserRepositoryMock).save(updatedUser);
    }

    @Test
    void updateLastGenerationTimestamp_ShouldReturnUserWithNewTimestamp_WhenUserWithIdExists()
    {
        Integer id = 10;
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser updatedUser = new AppUser(id, "name", "email", timestamp, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));
        given(appUserRepositoryMock.save(updatedUser)).willReturn(updatedUser);

        AppUser actual = appUserService.updateLastGenerationTimestamp(id, timestamp);

        assertThat(actual.getLastCardGenerationTime()).isEqualTo(timestamp);
    }

    @Test
    void updateLastGenerationTimestamp_ShouldThrow404_WhenUserWithGivenIdDoesntExist()
    {
        Integer id = 10;
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appUserService.updateLastGenerationTimestamp(id, timestamp));
    }

    @Test
    void updateLastVoteTimestamp_ShouldSaveUserWithNewTimestamp_WhenUserWithIdExists()
    {
        Integer id = 10;
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser updatedUser = new AppUser(id, "name", "email", null, timestamp, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));

        appUserService.updateLastVoteTimestamp(id, timestamp);

        verify(appUserRepositoryMock).save(updatedUser);
    }

    @Test
    void updateLastVoteTimestamp_ShouldReturnUserWithNewTimestamp_WhenUserWithIdExists()
    {
        Integer id = 10;
        AppUser unchangedUser = new AppUser(id, "name", "email", null, null, "USER");
        AppUser updatedUser = new AppUser(id, "name", "email", null, timestamp, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(unchangedUser));
        given(appUserRepositoryMock.save(updatedUser)).willReturn(updatedUser);

        AppUser actual = appUserService.updateLastVoteTimestamp(id, timestamp);

        assertThat(actual.getLastVoteTime()).isEqualTo(timestamp);
    }

    @Test
    void updateLastVoteTimestamp_ShouldThrow404_WhenUserWithGivenIdDoesntExist()
    {
        Integer id = 10;
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appUserService.updateLastVoteTimestamp(id, timestamp));
    }

    @Test
    void createUser_ShouldReturnANewUser_WhenEmailIsUniqueAndNameIsntBlankAndPasswordIsLongerThan7()
    {
        Integer id = 10;
        String email = "email";
        String name = "name";
        String password = "12345670";
        AppUser unsavedUser = new AppUser(null, name, email, null, null, "USER");
        AppUser savedUser = new AppUser(id, name, email, null, timestamp, "USER");

        given(appUserRepositoryMock.existsByEmail(email)).willReturn(false);
        given(appUserRepositoryMock.save(unsavedUser)).willReturn(savedUser);
        given(AuthService.encodePassword(password)).willReturn("e12345670");

        AppUser actual = appUserService.createUser(email, name, password);

        assertThat(actual).isEqualTo(savedUser);
    }

    @Test
    void createUser_ShouldSaveANewUser_WhenEmailIsUniqueAndNameIsntBlankAndPasswordIsLongerThan7()
    {
        Integer id = 10;
        String email = "email";
        String name = "name";
        String password = "12345670";
        AppUser unsavedUser = new AppUser(null, name, email, null, null, "USER");
        AppUser savedUser = new AppUser(id, name, email, null, null, "USER");

        given(appUserRepositoryMock.existsByEmail(email)).willReturn(false);
        given(appUserRepositoryMock.save(unsavedUser)).willReturn(savedUser);
        given(AuthService.encodePassword(password)).willReturn("e12345670");

        appUserService.createUser(email, name, password);

        verify(appUserRepositoryMock).save(unsavedUser);
    }

    @Test
    void createUser_ShouldSaveNewEncodedCredentials_WhenEmailIsUniqueAndNameIsntBlankAndPasswordIsLongerThan7()
    {
        Integer id = 10;
        String email = "email";
        String name = "name";
        String password = "12345670";
        String encodedPassword = "e12345670";
        AppUser unsavedUser = new AppUser(null, name, email, null, null, "USER");
        AppUser savedUser = new AppUser(id, name, email, null, null, "USER");
        Credentials newCredentials = new Credentials(id, encodedPassword);

        given(appUserRepositoryMock.existsByEmail(email)).willReturn(false);
        given(appUserRepositoryMock.save(unsavedUser)).willReturn(savedUser);
        given(AuthService.encodePassword(password)).willReturn(encodedPassword);

        appUserService.createUser(email, name, password);

        verify(jdbcAggregateTemplateMock).insert(newCredentials);
    }

    @Test
    void createUser_ShouldThrow409_WhenEmailIsNotUnique()
    {
        String email = "test@test.com";
        given(appUserRepositoryMock.existsByEmail(email)).willReturn(true);
        assertThrows(ConflictException.class, () -> appUserService.createUser(email, "name", "password"));
    }

    @Test
    void createUser_ShouldThrow422_WhenNameIsBlank()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.createUser("test@test.com", " ", "password"));
    }

    @Test
    void createUser_ShouldThrow422_WhenNameIsNull()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.createUser("test@test.com", null, "password"));
    }

    @Test
    void createUser_ShouldThrow422_WhenPasswordIsNull()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.createUser("test@test.com", "name", null));
    }

    @Test
    void createUser_ShouldThrow422_WhenPasswordIsShorterThan8()
    {
        assertThrows(UnprocessableEntityException.class, () -> appUserService.createUser("test@test.com", "name", "short"));
    }

    @Test
    void removeUser_ShouldRemoveUser_WhenUserExists()
    {
        Integer id = 10;
        AppUser user = new AppUser(id, "name", "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(user));

        appUserService.removeUser(id);

        verify(appUserRepositoryMock).delete(user);
    }

    @Test
    void removeUser_ShouldReturnUserId_WhenUserExists()
    {
        Integer id = 10;
        AppUser user = new AppUser(id, "name", "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(user));

        Integer actual = appUserService.removeUser(id);

        assertThat(actual).isEqualTo(id);
    }

    @Test
    void removeUser_ShouldRemoveUserCredentials_WhenUserExists()
    {
        Integer id = 10;
        AppUser user = new AppUser(id, "name", "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(user));

        appUserService.removeUser(id);

        verify(credentialsRepositoryMock).deleteById(id);
    }

    @Test
    void removeUser_ShouldRemoveAllUsersCards_WhenUserExists()
    {
        Integer id = 10;
        AppUser user = new AppUser(id, "name", "email", null, null, "USER");
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.of(user));

        appUserService.removeUser(id);

        verify(cardRemoteServiceMock).deleteAllCardsOfAUser(id);
    }

    @Test
    void removeUser_ShouldThrow404_WhenUserDoesntExist()
    {
        Integer id = 10;
        given(appUserRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> appUserService.removeUser(id));
    }
}
