package com.allegro.zabix.card.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

import com.allegro.zabix.card.data.Card;
import com.allegro.zabix.card.data.CardRepository;

@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
public class CardRepositoryTests
{
    private Card card1;
    private Card card2;
    private Card card3;
    private OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);

    @Autowired
    private CardRepository cardRepository;

    @BeforeEach
    void beforeEach()
    {
        cardRepository.deleteAll();
        card1 = cardRepository.save(new Card(10, 3, now));
        card2 = cardRepository.save(new Card(11, 3, now));
        card3 = cardRepository.save(new Card(11, 4, now));
    }

    @Test
    void findByFrogIdAndUserId_ShouldReturnUnfilteredCards_WhenUserIdAndFrogIdAreNull()
    {
        List<Card> actual = cardRepository.findByFrogIdAndUserId(null, null, 2, 0);

        assertThat(actual).containsExactly(card1, card2);
    }

    @Test
    void findByFrogIdAndUserId_ShouldReturnCardsWithUserId_WhenUserIdIsNotNull()
    {
        List<Card> actual = cardRepository.findByFrogIdAndUserId(null, 4, 2, 0);

        assertThat(actual).containsExactly(card3);
    }

    @Test
    void findByFrogIdAndUserId_ShouldReturnCardsWithFrogId_WhenFrogIdIsNotNull()
    {
        List<Card> actual = cardRepository.findByFrogIdAndUserId(11, null, 2, 0);

        assertThat(actual).containsExactly(card2, card3);
    }

    @Test
    void findByFrogIdAndUserId_ShouldReturnCardsWithUserIdAndFrogId_WhenUserIdAndFrogIdAreNotNull()
    {
        List<Card> actual = cardRepository.findByFrogIdAndUserId(11, 3, 2, 0);

        assertThat(actual).containsExactly(card2);
    }

    @Test
    void findByFrogIdAndUserId_ShouldReturnGivenPageOfCards_Always()
    {
        List<Card> actual = cardRepository.findByFrogIdAndUserId(null, null, 2, 2);

        assertThat(actual).containsExactly(card3);
    }
}
