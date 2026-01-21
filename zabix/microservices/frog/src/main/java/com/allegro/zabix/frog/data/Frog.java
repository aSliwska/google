package com.allegro.zabix.frog.data;


import java.sql.Timestamp;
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
 * Frog image uploaded to the site.
 */
@Data
@AllArgsConstructor(access = AccessLevel.PUBLIC, onConstructor = @__(@PersistenceCreator))
public class Frog
{
    private @Id @With @Sequence("frog_id_seq") Integer id;
    private @NonNull @Column("user_id") Integer userId;
    private @NonNull @Column("name") String name;
    private @NonNull @Column("image_url") String imageURL;

}
