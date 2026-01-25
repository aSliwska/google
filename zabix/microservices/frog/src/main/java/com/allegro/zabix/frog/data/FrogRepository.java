package com.allegro.zabix.frog.data;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Frog business logic.
 */
@Repository
public interface FrogRepository extends CrudRepository<Frog, Integer>
{
    Page<Frog> findAll(Pageable pageable);

    Page<Frog> findById(Integer id, Pageable pageable);

    @Query("SELECT * FROM frog WHERE ((:frogId IS NULL) OR (id = :frogId)) AND ((:appuserId IS NULL) OR (user_id = :appuserId)) AND (CAST(:frog_name AS text) IS NULL OR name LIKE :frog_name) ORDER BY id ASC LIMIT CAST(:pageSize AS integer) OFFSET CAST(:pageOffset as integer)")
    List<Frog> findByFrogIdAndUserIdAndFrogName(Integer frogId, Integer appuserId, String frog_name, int pageSize, long pageOffset);

    @Query("SELECT MAX(id) FROM frog")
    Integer getMaxFrogId();
}
