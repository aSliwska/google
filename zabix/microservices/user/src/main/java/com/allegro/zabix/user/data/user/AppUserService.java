package com.allegro.zabix.user.data.user;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.stereotype.Service;

import com.allegro.zabix.user.data.auth.AuthService;
import com.allegro.zabix.user.data.auth.Credentials;
import com.allegro.zabix.user.data.auth.CredentialsRepository;
import com.allegro.zabix.user.exceptions.ConflictException;
import com.allegro.zabix.user.exceptions.ResourceNotFoundException;
import com.allegro.zabix.user.exceptions.UnprocessableEntityException;
import com.allegro.zabix.user.utils.CardRemoteService;
import com.allegro.zabix.user.utils.ConfigProperties;

import lombok.extern.slf4j.Slf4j;

/**
 * Business logic for users.
 */
@Slf4j
@Service
public class AppUserService
{
    private AppUserRepository appUserRepository;
    private CredentialsRepository credentialsRepository;
    private JdbcAggregateTemplate jdbcAggregateTemplate;
    private ConfigProperties configProperties;
    private CardRemoteService cardRemoteService;
    private final int pageSize;
    private final int automationId;
    private final int adminId;

    public AppUserService(
        AppUserRepository appUserRepository, CredentialsRepository credentialsRepository, JdbcAggregateTemplate jdbcAggregateTemplate,
        ConfigProperties configProperties, CardRemoteService cardRemoteService
    )
    {
        this.appUserRepository = appUserRepository;
        this.credentialsRepository = credentialsRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
        this.configProperties = configProperties;
        this.cardRemoteService = cardRemoteService;
        this.pageSize = configProperties.pageSize();
        this.automationId = configProperties.automationId();
        this.adminId = configProperties.adminId();
    }

    /**
     * Performs actions on each service startup.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup()
    {
        // create default automation
        Optional<AppUser> automation = appUserRepository.findById(automationId);
        if (!automation.isPresent())
        {
            String automationPassword = configProperties.automationPassword();
            String automationName = configProperties.automationName();
            String automationEmail = configProperties.automationEmail();
            AppUser newAutomation = createUser(automationEmail, automationName, automationPassword);
            newAutomation.setUserRole("AUTOMATION");
            appUserRepository.save(newAutomation);
        }

        // create deafult admin
        Optional<AppUser> admin = appUserRepository.findById(adminId);
        if (!admin.isPresent())
        {
            String adminPassword = configProperties.adminPassword();
            String adminName = configProperties.adminName();
            String adminEmail = configProperties.adminEmail();
            AppUser newAdmin = createUser(adminEmail, adminName, adminPassword);
            newAdmin.setUserRole("ADMIN");
            appUserRepository.save(newAdmin);
        }
    }

    /**
     * Gets a page of users, filtering results based on given parameters. If no
     * additional parameters are given, returns a page from an unfiltered list of
     * all users.
     * 
     * @param page
     *            number of page to get from the database
     * @param nameSubstring
     *            substring that the name of a user must contain to be returned
     *            (case insensitive)
     * @return list of users limited by page size
     */
    public List<AppUser> getUsers(int page, String nameSubstring)
    {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("id"));
        String name = (nameSubstring != null) ? "%" + nameSubstring.toLowerCase().strip() + "%" : "%%";
        return appUserRepository.findByNameContaining(name, pageable.getPageSize(), pageable.getOffset());
    }

    /**
     * Finds a user with a given email (exact match).
     * 
     * @param email
     *            of the user to find
     * @return user with the given email
     * @throws ResourceNotFoundException
     *             when user with that exact email doesn't exist
     */
    public AppUser getUserByEmail(String email)
    {
        AppUser user = appUserRepository.findByEmail(email);

        if (user == null)
        {
            throw new ResourceNotFoundException("User with given email doesn't exist.");
        }

        return user;
    }

    /**
     * Gets a user with given ID.
     * 
     * @param id
     *            of a user
     * @return user with a given ID
     */
    public AppUser getUserById(Integer id)
    {
        Optional<AppUser> user = appUserRepository.findById(id);

        if (!user.isPresent())
        {
            throw new ResourceNotFoundException("User with given ID doesn't exist.");
        }

        return user.get();
    }

    /**
     * Changes name of the user with the given ID to the specified value.
     * 
     * @param id
     *            of the user whose name should be changed
     * @param newName
     *            new name to give to the user (not blank)
     * @return user with a changed name
     */
    public AppUser changeUsername(Integer id, String newName)
    {
        if (newName == null || newName.isBlank())
        {
            throw new UnprocessableEntityException("Username cannot be blank.");
        }

        AppUser user = getUserById(id);
        user.setName(newName);
        return appUserRepository.save(user);
    }

    /**
     * Changes user's timestamp that indicates when was the last time they generated
     * new cards.
     * 
     * @param userId
     *            id of the user whose timestamp should be changed
     * @param time
     *            new "last card generation" timestamp
     * @return updated user
     */
    public AppUser updateLastGenerationTimestamp(Integer userId, OffsetDateTime time)
    {
        AppUser user = getUserById(userId);
        user.setLastCardGenerationTime(time);
        return appUserRepository.save(user);
    }

    /**
     * Changes user's timestamp that indicates when was the last time they voted for
     * a frog.
     * 
     * @param userId
     *            id of the user whose timestamp should be changed
     * @param time
     *            new "vote" timestamp
     * @return updated user
     */
    public AppUser updateLastVoteTimestamp(Integer userId, OffsetDateTime time)
    {
        AppUser user = getUserById(userId);
        user.setLastVoteTime(time);
        return appUserRepository.save(user);
    }

    /**
     * Creates a new user.
     * 
     * @param email
     *            of the new user
     * @param name
     *            of the new user
     * @param password
     *            of the new user, in plaintext
     * @return newly created user
     */
    public AppUser createUser(String email, String name, String password)
    {
        if (appUserRepository.existsByEmail(email))
        {
            throw new ConflictException("User with given email already exists.");
        }

        if (name == null || name.isBlank())
        {
            throw new UnprocessableEntityException("Username cannot be blank.");
        }

        if (password == null || password.length() < 8)
        {
            throw new UnprocessableEntityException("Password must have at least 8 characters.");
        }

        String hashedPassword = AuthService.encodePassword(password);

        AppUser user = new AppUser(name, email);
        user = appUserRepository.save(user);

        Credentials credentials = new Credentials(user.getId(), hashedPassword);
        jdbcAggregateTemplate.insert(credentials);

        return user;
    }

    /**
     * Deletes a user.
     * 
     * @param id
     *            of the user to delete
     * @return id of the deleted user
     */
    public Integer removeUser(Integer id)
    {
        AppUser user = getUserById(id);

        credentialsRepository.deleteById(user.getId());
        appUserRepository.delete(user);

        cardRemoteService.deleteAllCardsOfAUser(id);

        return id;
    }
}
