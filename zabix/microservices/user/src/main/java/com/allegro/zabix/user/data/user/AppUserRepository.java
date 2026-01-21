package com.allegro.zabix.user.data.user;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * User repository for communication with the database.
 */
@Repository
public interface AppUserRepository extends CrudRepository<AppUser, Integer>
{
    Page<AppUser> findAll(Pageable pageable);

    /**
     * Gets a page of users after filtering by a name substring (case insensitive)
     * if it is not blank.
     */
    @Query("SELECT * FROM appuser WHERE LOWER(name) LIKE LOWER(:name) ORDER BY id ASC LIMIT :pageSize OFFSET :pageOffset")
    List<AppUser> findByNameContaining(String name, int pageSize, long pageOffset);

    AppUser findByEmail(String email);

    boolean existsByEmail(String email);
}
