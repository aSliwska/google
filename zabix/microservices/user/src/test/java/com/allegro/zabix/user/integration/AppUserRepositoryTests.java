package com.allegro.zabix.user.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;

@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class AppUserRepositoryTests
{
    private AppUser user1;
    private AppUser user2;
    private AppUser user3;

    @Autowired
    private AppUserRepository appUserRepository;

    @BeforeEach
    void beforeEach()
    {
        user1 = appUserRepository.save(new AppUser("USER-1", "user1@email.com"));
        user2 = appUserRepository.save(new AppUser("user-02", "user2@email.com"));
        user3 = appUserRepository.save(new AppUser("USER-03", "user3@email.com"));
    }

    @AfterEach
    void afterEach()
    {
        appUserRepository.delete(user1);
        appUserRepository.delete(user2);
        appUserRepository.delete(user3);
    }

    @Test
    void findByNameContaining_ShouldReturnUsersWithMatchingPartsOfNamesCaseInsensitive_WhenGivenNonEmptySubstring()
    {
        List<AppUser> actual = appUserRepository.findByNameContaining("%R-0%", 2, 0);

        assertThat(actual).containsExactly(user2, user3);
    }

    @Test
    void findByNameContaining_ShouldReturnUnfilteredUsers_WhenGivenEmptySubstring()
    {
        // need to offset because of the default service users added to the database.
        // cannot remove them for the test as that would affect other test classes.
        List<AppUser> actual = appUserRepository.findByNameContaining("%%", 2, 2);

        assertThat(actual).containsExactly(user1, user2);
    }

    @Test
    void findByNameContaining_ShouldReturnAskedForPageOfUsers_Always()
    {
        List<AppUser> actual = appUserRepository.findByNameContaining("%r-%", 2, 2);

        assertThat(actual).containsExactly(user3);
    }
}
