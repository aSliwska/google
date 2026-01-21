package com.allegro.zabix.user.data.auth;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Column;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import lombok.With;

/**
 * Credentials of a user. Defined separately so they're never accidentally
 * returned.
 */
@Data
@AllArgsConstructor(access = AccessLevel.PUBLIC, onConstructor = @__(@PersistenceCreator))
public class Credentials
{
    private @Id @With @Column("user_id") Integer userId;
    private @NonNull @Column("hashed_password") String hashedPassword;
}
