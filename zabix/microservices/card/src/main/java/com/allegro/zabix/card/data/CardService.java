package com.allegro.zabix.card.data;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.allegro.zabix.card.exceptions.GatewayTimeoutException;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.exceptions.TooManyRequestsException;
import com.allegro.zabix.card.utils.ConfigProperties;
import com.allegro.zabix.card.utils.FrogRemoteService;

import lombok.extern.slf4j.Slf4j;

import com.allegro.zabix.card.utils.AppUserRemoteService;

/**
 * Business logic for users.
 */
@Service
@Slf4j
public class CardService
{
    private CardRepository cardRepository;
    private AppUserRemoteService appUserRemoteService;
    private FrogRemoteService frogRemoteService;
    private Random randomGenerator;
    private final int pageSize;
    private final int maxCardsToGeneratePerDayForUser;

    public CardService(
        CardRepository cardRepository, ConfigProperties configProperties, AppUserRemoteService appUserRemoteService,
        FrogRemoteService frogRemoteService
    )
    {
        this.cardRepository = cardRepository;
        this.appUserRemoteService = appUserRemoteService;
        this.frogRemoteService = frogRemoteService;
        this.randomGenerator = new Random();
        this.pageSize = configProperties.pageSize();
        this.maxCardsToGeneratePerDayForUser = configProperties.maxCardsToGeneratePerDayForUser();
    }

    /**
     * Gets a page of cards, filtering results based on given parameters. If no
     * additional parameters are given, returns a page from an unfiltered list of
     * all cards.
     * 
     * @param page
     *            number of page to get from the database
     * @param frogId
     *            id of a frog to filter with (or null to skip filtering)
     * @param userId
     *            id of a user to filter with (or null to skip filtering)
     * @return list of cards limited by page size
     */
    public List<Card> getCards(int page, Integer frogId, Integer userId)
    {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("id"));
        return cardRepository.findByFrogIdAndUserId(frogId, userId, pageable.getPageSize(), pageable.getOffset());
    }

    /**
     * Gets a card with given ID.
     * 
     * @param cardId
     *            id of a card to get
     * @return card with given ID
     */
    public Card getCardById(int cardId)
    {
        Optional<Card> card = cardRepository.findById(cardId);

        if (!card.isPresent())
        {
            throw new ResourceNotFoundException("Card with given ID doesn't exist.");
        }

        return card.get();
    }

    /**
     * Changes the owner of the card.
     * 
     * @param cardId
     *            id of the card to change the owner of
     * @param userId
     *            id of the new owner (user)
     * @return card with changed owner
     */
    public Card changeCardOwner(int cardId, Integer userId)
    {
        Card card = getCardById(cardId);

        if (card == null)
        {
            throw new ResourceNotFoundException("Card with given ID doesn't exist.");
        }

        AppUser user = appUserRemoteService.getUserById(userId);

        if (user == null)
        {
            throw new ResourceNotFoundException("User with given ID doesn't exist.");
        }

        card.setAppuserId(userId);
        return cardRepository.save(card);
    }

    /**
     * Generates a set number of cards for a user. Will not generate new cards if
     * user already used this functionality today. Frogs for the cards are chosen at
     * random.
     * 
     * @param userId
     *            id of the user to generate cards for
     * @return generated cards
     */
    public List<Card> generateCards(Integer userId)
    {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime today = now.truncatedTo(ChronoUnit.DAYS);

        AppUser user = appUserRemoteService.getUserById(userId);

        OffsetDateTime lastGenerationTime = user.getLastCardGenerationTime();

        if ((lastGenerationTime != null) && !lastGenerationTime.isBefore(today))
        {
            throw new TooManyRequestsException("Cannot generate cards more than once a day per user.");
        }

        Integer maxFrogId = frogRemoteService.getMaxFrogId();

        AppUser updatedUser = appUserRemoteService.patchLastCardGenerationTime(userId, now);
        if (updatedUser == null || !updatedUser.getLastCardGenerationTime().isEqual(now))
        {
            throw new GatewayTimeoutException("Last generation time not updated.");
        }

        Stream<Integer> generatedFrogIds = randomGenerator.ints(maxCardsToGeneratePerDayForUser, 1, maxFrogId + 1).boxed();
        List<Card> newCards = generatedFrogIds.map(frogId -> new Card(frogId, userId, now)).toList();
        cardRepository.saveAll(newCards);

        return newCards;
    }

    /**
     * Deletes a card.
     * 
     * @param cardId
     *            id of the card to delete
     * @return id of the deleted card
     */
    public int removeCard(int cardId)
    {
        Card card = getCardById(cardId);
        cardRepository.delete(card);
        return cardId;
    }

    /**
     * Removes all cards of a user with given ID.
     * 
     * @param userId
     *            id of a user whose cards should be deleted
     * @return ids of all deleted cards
     */
    public List<Integer> removeUserCards(Integer userId)
    {
        List<Card> cards = cardRepository.findByAppuserId(userId);
        cardRepository.deleteAll(cards);
        return cards.stream().map(Card::getId).toList();
    }
}
