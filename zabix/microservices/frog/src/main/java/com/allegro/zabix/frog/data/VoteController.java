package com.allegro.zabix.frog.data;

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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.http.MediaType;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;

/**
 * Provides REST endpoints for frogs.
 */
@RestController
@RequestMapping("/vote")
@CrossOrigin
@Slf4j
public class VoteController
{
    private VoteService voteService;

    public VoteController(VoteService voteService)
    {
        this.voteService = voteService;
    }

    private record CastVoteBody(Integer frogId)
    {
    }

    @Operation(summary = "Cast a vote")
    @PostMapping("")
    public Vote castVote(@AuthenticationPrincipal(errorOnInvalidType=true) Jwt jwt, @RequestBody @Parameter(description = "Frog vote details") CastVoteBody body)
    {
        Integer userId = Integer.parseInt(jwt.getClaimAsString("id"));
        return voteService.castVote(userId, body.frogId);
    }


}
