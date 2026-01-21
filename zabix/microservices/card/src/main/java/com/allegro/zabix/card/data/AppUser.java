package com.allegro.zabix.card.data;

import java.time.OffsetDateTime;

import org.springframework.data.annotation.PersistenceCreator;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import lombok.With;

/**
 * User of the website.
 */
@Data
@AllArgsConstructor(access = AccessLevel.PUBLIC, onConstructor = @__(@PersistenceCreator))
public class AppUser
{
    private @With Integer id;
    private @NonNull String name;
    private @NonNull String email;

    // when was the last time the user has generated new cards? only editable by
    // AUTOMATION
    private OffsetDateTime lastCardGenerationTime;

    // when was the last time the user has voted for a frog? only editable by
    // AUTOMATION
    private OffsetDateTime lastVoteTime;
    private @NonNull String userRole;

    /**
     * USER - user that plays zabix with normal priviledges
     * 
     * ADMIN - can do everything
     * 
     * AUTOMATION - only has access to endpoints protected by AutomationSecurity
     * through which it can edit user resources that the user cannot edit themselves
     */
    public enum UserRole
    {
        USER, ADMIN, AUTOMATION
    }
}
