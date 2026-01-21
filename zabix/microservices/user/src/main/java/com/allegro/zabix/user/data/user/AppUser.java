package com.allegro.zabix.user.data.user;

import java.time.OffsetDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Sequence;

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
    private @Id @With @Sequence("appuser_id_seq") Integer id;
    private @NonNull String name;
    private @NonNull String email;

    // when was the last time the user has generated new cards? only editable by
    // AUTOMATION
    private @Column("last_card_generation_time") OffsetDateTime lastCardGenerationTime;

    // when was the last time the user has voted for a frog? only editable by
    // AUTOMATION
    private @Column("last_vote_time") OffsetDateTime lastVoteTime;
    private @NonNull @Column("user_role") String userRole;

    public AppUser(String name, String email)
    {
        this(null, name, email, null, null, UserRole.USER.name());
    }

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
