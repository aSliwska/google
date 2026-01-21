package com.allegro.zabix.card.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.data.Card;
import com.allegro.zabix.card.data.CardRepository;
import com.allegro.zabix.card.data.CardService;
import com.allegro.zabix.card.exceptions.GatewayTimeoutException;
import com.allegro.zabix.card.exceptions.ResourceNotFoundException;
import com.allegro.zabix.card.exceptions.TooManyRequestsException;
import com.allegro.zabix.card.utils.AppUserRemoteService;
import com.allegro.zabix.card.utils.ConfigProperties;
import com.allegro.zabix.card.utils.FrogRemoteService;

public class CardServiceTests
{
    private static final OffsetDateTime timestamp = OffsetDateTime.parse("2025-12-20T12:34:55Z");
    private static final Card card1 = new Card(5, 99, 3, timestamp);
    private static final Card card2 = new Card(6, 98, 3, timestamp);
    private static final Card card3 = new Card(7, 99, 4, timestamp);
    private static final AppUser user1 = new AppUser(3, "user-1", "user1@email.com", null, null, "USER");
    private static final Integer maxCardsToGeneratePerDayForUser = 2;
    private static final Integer pageSize = 2;

    private AutoCloseable mocks;
    @Mock
    private ConfigProperties configPropertiesMock;
    @Mock
    private CardRepository cardRepositoryMock;
    @Mock
    private AppUserRemoteService appUserRemoteServiceMock;
    @Mock
    private FrogRemoteService frogRemoteServiceMock;

    private MockedConstruction<Random> randomMockConstruction;
    private Random randomMock;
    private MockedStatic<OffsetDateTime> offsetDateTimeMock;

    private CardService cardService;

    @BeforeEach
    void beforeEach()
    {
        mocks = MockitoAnnotations.openMocks(this);
        randomMockConstruction = mockConstruction(Random.class);
        offsetDateTimeMock = Mockito.mockStatic(OffsetDateTime.class);

        given(configPropertiesMock.maxCardsToGeneratePerDayForUser()).willReturn(maxCardsToGeneratePerDayForUser);
        given(configPropertiesMock.pageSize()).willReturn(pageSize);

        cardService = new CardService(cardRepositoryMock, configPropertiesMock, appUserRemoteServiceMock, frogRemoteServiceMock);
        randomMock = randomMockConstruction.constructed().get(0);
    }

    @AfterEach
    void afterEach() throws Exception
    {
        offsetDateTimeMock.close();
        randomMockConstruction.close();
        mocks.close();
    }

    @Test
    void getCards_ShouldReturnAPageOfUnfilteredCards_WhenFrogIdAndUserIdAreNull()
    {
        List<Card> expected = List.of(card1, card2, card3);

        given(cardRepositoryMock.findByFrogIdAndUserId(null, null, pageSize, 0)).willReturn(expected);

        List<Card> actual = cardService.getCards(0, null, null);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void getCards_ShouldFilterCardsByUserId_WhenUserIdIsNotNull()
    {
        List<Card> expected = List.of(card1, card2);

        given(cardRepositoryMock.findByFrogIdAndUserId(null, 3, pageSize, 0)).willReturn(expected);

        List<Card> actual = cardService.getCards(0, null, 3);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void getCards_ShouldFilterCardsByFrogId_WhenFrogIdIsNotNull()
    {
        List<Card> expected = List.of(card1);

        given(cardRepositoryMock.findByFrogIdAndUserId(99, 3, pageSize, 0)).willReturn(expected);

        List<Card> actual = cardService.getCards(0, 99, 3);

        assertThat(actual).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void getCardById_ShouldReturnCardWithGivenId_WhenCardWithThatIdExists()
    {
        Integer id = card1.getId();
        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(card1));

        Card actual = cardService.getCardById(id);

        assertThat(actual).isEqualTo(card1);
    }

    @Test
    void getCardById_ShouldThrow404_WhenCardWithGivenIdDoesntExist()
    {
        Integer id = 10;
        given(cardRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.getCardById(id));
    }

    @Test
    void changeCardOwner_ShouldSaveNewOwnerId_WhenCardAndUserExist()
    {
        Integer id = 10;
        Integer userId = user1.getId();
        Card cardToChange = new Card(id, 14, timestamp);
        Card changedCard = new Card(id, userId, timestamp);
        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(cardToChange));
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user1);

        cardService.changeCardOwner(id, userId);

        verify(cardRepositoryMock).save(changedCard);
    }

    @Test
    void changeCardOwner_ShouldReturnCardWithNewOwnerId_WhenCardAndUserExist()
    {
        Integer id = 10;
        Integer userId = user1.getId();
        Card cardToChange = new Card(id, 14, timestamp);
        Card changedCard = new Card(id, userId, timestamp);
        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(cardToChange));
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user1);
        given(cardRepositoryMock.save(changedCard)).willReturn(changedCard);

        Card actual = cardService.changeCardOwner(id, userId);

        assertThat(actual).isEqualTo(changedCard);
    }

    @Test
    void changeCardOwner_ShouldThrow404_WhenCardIsNotInDatabase()
    {
        Integer id = 10;
        given(cardRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.changeCardOwner(id, 3));
    }

    @Test
    void changeCardOwner_ShouldThrow404_WhenUserIsNotInDatabase()
    {
        Integer id = 10;
        Integer userId = user1.getId();
        Card cardToChange = new Card(id, 14, timestamp);
        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(cardToChange));
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> cardService.changeCardOwner(id, userId));
    }

    @Test
    void generateCards_ShouldGenerateAndSaveCardsWithRandomIdsSmallerThanMaxFrogId_WhenLastCardGenerationWasNotToday()
    {
        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", timestamp.minusDays(1), null, "USER");
        Integer maxFrogId = 1000;
        AppUser updatedUser = new AppUser(userId, "user-2", "user2@email.com", timestamp, null, "USER");
        Card card1 = new Card(123, userId, timestamp);
        Card card2 = new Card(124, userId, timestamp);

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);
        given(frogRemoteServiceMock.getMaxFrogId()).willReturn(maxFrogId);
        given(appUserRemoteServiceMock.patchLastCardGenerationTime(userId, timestamp)).willReturn(updatedUser);
        given(randomMock.ints(maxCardsToGeneratePerDayForUser, 1, maxFrogId + 1))
            .willReturn(IntStream.iterate(123, i -> i + 1).limit(maxCardsToGeneratePerDayForUser));

        cardService.generateCards(userId);

        verify(cardRepositoryMock).saveAll(List.of(card1, card2));
    }

    @Test
    void generateCards_ShouldGenerateAndSaveCardsWithRandomIdsSmallerThanMaxFrogId_WhenLastCardGenerationIsNull()
    {
        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", null, null, "USER");
        Integer maxFrogId = 1000;
        AppUser updatedUser = new AppUser(userId, "user-2", "user2@email.com", timestamp, null, "USER");
        Card card1 = new Card(123, userId, timestamp);
        Card card2 = new Card(124, userId, timestamp);

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);
        given(frogRemoteServiceMock.getMaxFrogId()).willReturn(maxFrogId);
        given(appUserRemoteServiceMock.patchLastCardGenerationTime(userId, timestamp)).willReturn(updatedUser);
        given(randomMock.ints(maxCardsToGeneratePerDayForUser, 1, maxFrogId + 1))
            .willReturn(IntStream.iterate(123, i -> i + 1).limit(maxCardsToGeneratePerDayForUser));

        cardService.generateCards(userId);

        verify(cardRepositoryMock).saveAll(List.of(card1, card2));
    }

    @Test
    void generateCards_ShouldReturnGeneratedCards_WhenCardGenerationWasSuccessfull()
    {
        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", timestamp.minusDays(1), null, "USER");
        Integer maxFrogId = 1000;
        AppUser updatedUser = new AppUser(userId, "user-2", "user2@email.com", timestamp, null, "USER");
        Card card1 = new Card(123, userId, timestamp);
        Card card2 = new Card(124, userId, timestamp);

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);
        given(frogRemoteServiceMock.getMaxFrogId()).willReturn(maxFrogId);
        given(appUserRemoteServiceMock.patchLastCardGenerationTime(userId, timestamp)).willReturn(updatedUser);
        given(randomMock.ints(maxCardsToGeneratePerDayForUser, 1, maxFrogId + 1))
            .willReturn(IntStream.iterate(123, i -> i + 1).limit(maxCardsToGeneratePerDayForUser));

        List<Card> actual = cardService.generateCards(userId);

        assertThat(actual).containsExactlyInAnyOrder(card1, card2);
    }

    @Test
    void generateCards_ShouldUpdateLastCardGenerationTime_WhenLastCardGenerationWasNotToday()
    {

        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", timestamp.minusDays(1), null, "USER");
        Integer maxFrogId = 1000;
        AppUser updatedUser = new AppUser(userId, "user-2", "user2@email.com", timestamp, null, "USER");

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);
        given(frogRemoteServiceMock.getMaxFrogId()).willReturn(maxFrogId);
        given(appUserRemoteServiceMock.patchLastCardGenerationTime(userId, timestamp)).willReturn(updatedUser);
        given(randomMock.ints(maxCardsToGeneratePerDayForUser, 1, maxFrogId + 1))
            .willReturn(IntStream.iterate(123, i -> i + 1).limit(maxCardsToGeneratePerDayForUser));

        cardService.generateCards(userId);

        verify(appUserRemoteServiceMock).patchLastCardGenerationTime(userId, timestamp);
    }

    @Test
    void generateCards_ShouldThrow404_WhenUserIsNotInDatabase()
    {
        Integer userId = 100;

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willThrow(ResourceNotFoundException.class);

        assertThrows(ResourceNotFoundException.class, () -> cardService.generateCards(userId));
    }

    @Test
    void generateCards_ShouldThrow429_WhenUserAlreadyGeneratedCardsToday()
    {
        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", timestamp.minusMinutes(1), null, "USER");

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);

        assertThrows(TooManyRequestsException.class, () -> cardService.generateCards(userId));
    }

    @Test
    void generateCards_ShouldThrow504_WhenUpdatingLastCardGenerationTimeFailed()
    {
        Integer userId = 100;
        AppUser user = new AppUser(userId, "user-2", "user2@email.com", timestamp.minusDays(1), null, "USER");
        Integer maxFrogId = 1000;

        offsetDateTimeMock.when(() -> OffsetDateTime.now(ZoneOffset.UTC)).thenReturn(timestamp);
        given(appUserRemoteServiceMock.getUserById(userId)).willReturn(user);
        given(frogRemoteServiceMock.getMaxFrogId()).willReturn(maxFrogId);
        given(appUserRemoteServiceMock.patchLastCardGenerationTime(userId, timestamp)).willReturn(user);

        assertThrows(GatewayTimeoutException.class, () -> cardService.generateCards(userId));
    }

    @Test
    void removeCard_ShouldDeleteCardWithGivenId_WhenCardExists()
    {
        Integer id = card1.getId();

        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(card1));

        cardService.removeCard(id);

        verify(cardRepositoryMock).delete(card1);
    }

    @Test
    void removeCard_ShouldReturnCardId_WhenCardWasDeleted()
    {
        Integer id = card1.getId();

        given(cardRepositoryMock.findById(id)).willReturn(Optional.of(card1));

        Integer actual = cardService.removeCard(id);

        assertThat(actual).isEqualTo(id);
    }

    @Test
    void removeCard_ShouldThrow404_WhenCardDoesntExist()
    {
        Integer id = card1.getId();

        given(cardRepositoryMock.findById(id)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.removeCard(id));
    }

    @Test
    void removeUserCards_ShouldDeleteAllCardsOfAnOwner_WhenAnyExist()
    {
        Integer userId = user1.getId();
        List<Card> cardsToDelete = List.of(card1, card2);

        given(cardRepositoryMock.findByAppuserId(userId)).willReturn(cardsToDelete);

        cardService.removeUserCards(userId);

        verify(cardRepositoryMock).deleteAll(cardsToDelete);
    }

    @Test
    void removeUserCards_ShouldReturnIdsOfDeletedCards_WhenAnyWereDeleted()
    {
        Integer userId = user1.getId();
        List<Card> cardsToDelete = List.of(card1, card2);

        given(cardRepositoryMock.findByAppuserId(userId)).willReturn(cardsToDelete);

        List<Integer> actual = cardService.removeUserCards(userId);

        assertThat(actual).containsExactlyInAnyOrder(card1.getId(), card2.getId());
    }

    @Test
    void removeUserCards_ShouldReturnAnEmptyList_WhenUserOwnedNoCards()
    {
        Integer userId = user1.getId();
        List<Card> cardsToDelete = List.of();

        given(cardRepositoryMock.findByAppuserId(userId)).willReturn(cardsToDelete);

        List<Integer> actual = cardService.removeUserCards(userId);

        assertThat(actual).isEmpty();
    }

    @Test
    void removeUserCards_ShouldNotDeleteAnyCard_WhenUserOwnedNoCards()
    {
        Integer userId = user1.getId();
        List<Card> cardsToDelete = List.of();

        given(cardRepositoryMock.findByAppuserId(userId)).willReturn(cardsToDelete);

        cardService.removeUserCards(userId);

        verify(cardRepositoryMock).deleteAll(cardsToDelete);

    }
}
