package com.allegro.zabix.user.data.auth;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Operations on the credentials table.
 */
@Repository
public interface CredentialsRepository extends CrudRepository<Credentials, Integer>
{
}
