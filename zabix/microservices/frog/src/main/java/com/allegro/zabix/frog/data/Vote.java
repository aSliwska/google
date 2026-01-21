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

@Data
@AllArgsConstructor(access = AccessLevel.PUBLIC, onConstructor = @__(@PersistenceCreator))
public class Vote
{
    private @Id @With @Sequence("vote_id_seq") Integer id;
    private @NonNull @Column("frog_id") Integer userId;
    private @NonNull @Column("appuser_id") Integer frogId;
    private @NonNull @Column("time_voted") Timestamp timeVoted;
}