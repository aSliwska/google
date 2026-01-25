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
@RequestMapping("/frog")
@CrossOrigin
@Slf4j
public class FrogController
{
    private FrogService frogService;

    public FrogController(FrogService frogService)
    {
        this.frogService = frogService;
    }

    @Operation(summary = "Search frogs.")
    @GetMapping("")
    public List<Frog> getFrogs(
        @RequestParam(required = true) @Parameter(description = "Page number", example = "2") int page,
        @RequestParam(required = false) @Parameter(description = "Frog ID", example = "1") Integer frogId,
        @RequestParam(required = false) @Parameter(description = "User ID", example = "2") Integer userId,
        @RequestParam(required = false) @Parameter(description = "Frog name pattern", example = "Examplius Frogius") String frog_name
    )
    {
        return frogService.getFrogs(page, frogId, userId, frog_name);
    }

    @Operation(summary = "Upload a frog")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Frog postFrog(@AuthenticationPrincipal(errorOnInvalidType=true) Jwt jwt, @RequestPart String name, @RequestPart MultipartFile frog_image)
    {
        Integer userId = Integer.parseInt(jwt.getClaimAsString("id"));
        return frogService.createFrog(userId, name, frog_image);
    }

    @Operation(summary = "Remove a frog.")
    @DeleteMapping("/{frogId}")
    public Integer removeFrog(@PathVariable @Parameter(description = "Frog ID", example = "2") Integer frogId)
    {
        return frogService.removeFrog(frogId);
    }

    record GetMaxFrogIdBody(Integer maxFrogId)
    {
    }

    @Operation(summary = "Get max id of a frog.")
    @GetMapping("/max-id")
    public GetMaxFrogIdBody getMaxFrogId()
    {
        return new GetMaxFrogIdBody(frogService.getMaxFrogId());
    }
}
