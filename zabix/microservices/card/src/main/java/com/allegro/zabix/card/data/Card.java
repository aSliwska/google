package com.allegro.zabix.card.data;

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
 * Card of a frog owned by a user.
 */
@Data
@AllArgsConstructor(access = AccessLevel.PUBLIC, onConstructor = @__(@PersistenceCreator))
public class Card
{
    private @Id @With @Sequence("card_id_seq") Integer id;
    private @NonNull @Column("frog_id") Integer frogId;
    private @NonNull @Column("appuser_id") Integer appuserId;
    private @NonNull @Column("time_of_creation") OffsetDateTime timeOfCreation;

    public Card(Integer frogId, Integer appuserId, OffsetDateTime timeOfCreation)
    {
        this(null, frogId, appuserId, timeOfCreation);
    }
}
