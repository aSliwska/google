package com.allegro.zabix.card.data;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;

/**
 * Provides REST endpoints for cards.
 */
@RestController
@RequestMapping("/card")
@CrossOrigin
@Slf4j
public class CardController
{
    private CardService cardService;

    public CardController(CardService cardService)
    {
        this.cardService = cardService;
    }

    record ErrorResponse(String type, String title, int status, String detail, String instance)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Card[].class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @Operation(summary = "Search cards.")
    @GetMapping("")
    public List<Card> getUsers(
        @RequestParam(required = true) @Parameter(description = "Page number", example = "0") int page,
        @RequestParam(required = false) @Parameter(description = "Frog ID", example = "1") Integer frogId,
        @RequestParam(required = false) @Parameter(description = "User ID", example = "3") Integer userId
    )
    {
        return cardService.getCards(page, frogId, userId);
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "Card with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @Operation(summary = "Get card by ID.")
    @GetMapping("/{cardId}")
    public Card getCardById(@PathVariable @Parameter(description = "Card ID", example = "1") Integer cardId)
    {
        return cardService.getCardById(cardId);
    }

    private record BodyWithUserId(Integer userId)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "403", description = "Only resource owners permitted.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "User or card with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Change the owner of a card.")
    @PatchMapping("/{cardId}")
    public Card changeCardOwner(
        @PathVariable @Parameter(description = "Card ID", example = "1") Integer cardId,
        @RequestBody @Parameter(description = "New owner's user ID", example = "{\"userId\":\"2\"}") BodyWithUserId body
    )
    {
        return cardService.changeCardOwner(cardId, body.userId());
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Card[].class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "429", description = "Cannot generate cards more than once a day.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "504", description = "Couldn't connect to another service.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Generate cards for a user.")
    @PostMapping("")
    public List<Card> generateCards(@AuthenticationPrincipal Jwt jwt)
    {
        Integer userId = Integer.parseInt(jwt.getClaimAsString("id"));
        return cardService.generateCards(userId);
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Integer.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "403", description = "Only resource owners permitted.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "Card with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Remove a card.")
    @DeleteMapping("/{cardId}")
    public Integer removeCard(@PathVariable @Parameter(description = "Card ID", example = "1") Integer cardId)
    {
        return cardService.removeCard(cardId);
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = Integer.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "403", description = "Only AUTOMATION users permitted.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Remove all cards that belong to a user.")
    @DeleteMapping("")
    public List<Integer> removeUsersCards(
        @RequestParam(required = true) @Parameter(description = "User ID whose cards should be deleted", example = "3") Integer userId
    )
    {
        return cardService.removeUserCards(userId);
    }
}
