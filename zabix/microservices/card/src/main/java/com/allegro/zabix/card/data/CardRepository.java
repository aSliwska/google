package com.allegro.zabix.card.data;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Card business logic.
 */
@Repository
public interface CardRepository extends CrudRepository<Card, Integer>
{
    Page<Card> findAll(Pageable pageable);

    Page<Card> findByFrogId(Integer frog_id, Pageable pageable);

    List<Card> findByAppuserId(Integer appuser_id);

    /**
     * Gets a page of cards after filtering by a user ID and/or frog ID if they're
     * not nulls.
     */
    @Query("SELECT * FROM card WHERE ((:frogId IS NULL) OR (frog_id = :frogId)) AND ((:appuserId IS NULL) OR (appuser_id = :appuserId)) ORDER BY id ASC LIMIT :pageSize OFFSET :pageOffset")
    List<Card> findByFrogIdAndUserId(Integer frogId, Integer appuserId, int pageSize, long pageOffset);
}
