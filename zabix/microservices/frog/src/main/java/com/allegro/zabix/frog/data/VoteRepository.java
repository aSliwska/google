package com.allegro.zabix.frog.data;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Voting business logic.
 */
@Repository
public interface VoteRepository extends CrudRepository<Vote, Integer>
{
    Page<Vote> findAll(Pageable pageable);
    Page<Vote> findById(Integer id, Pageable pageable);
}
