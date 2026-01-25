package com.allegro.zabix.user.data.user;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.allegro.zabix.user.data.auth.AuthService;
import com.allegro.zabix.user.exceptions.UnauthorizedException;
import com.allegro.zabix.user.utils.DataUtils;
import com.allegro.zabix.user.utils.DataUtils.UserLoginCredentials;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

/**
 * Provides REST endpoints for users.
 */
@RestController
@RequestMapping("/user")
@CrossOrigin
@Slf4j
public class AppUserController
{
    private AppUserService appUserService;
    private AuthService authService;
    private final Counter successfulLoginsCounter;

    public AppUserController(AppUserService appUserService, AuthService authService, MeterRegistry registry)
    {
        this.appUserService = appUserService;
        this.authService = authService;
        this.successfulLoginsCounter = Counter.builder("successful_logins_total")
            .description("Total number of successful logins")
            .tag("type", "login")
            .register(registry);
    }

    record ErrorResponse(String type, String title, int status, String detail, String instance)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser[].class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @Operation(summary = "Search users.")
    @GetMapping("")
    public List<AppUser> getUsers(
        @RequestParam(required = true) @Parameter(description = "Page number", example = "0") int page,
        @RequestParam(required = false) @Parameter(description = "Name substring", example = "sys") String nameSubstring
    )
    {
        return appUserService.getUsers(page, nameSubstring);
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "User with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @Operation(summary = "Get user by ID.")
    @GetMapping("/{userId}")
    public AppUser getUserById(@PathVariable @Parameter(description = "User ID", example = "3") Integer userId)
    {
        return appUserService.getUserById(userId);
    }

    private record ChangeUsernameBody(String newName)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser.class))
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
    @ApiResponse(responseCode = "404", description = "User with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "422", description = "New username cannot be null or blank.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Change a name of a user.")
    @PatchMapping("/{userId}")
    public AppUser changeUsername(
        @PathVariable @Parameter(description = "User ID", example = "3") Integer userId,
        @RequestBody @Parameter(description = "New username", example = "{\"newName\":\"zabix_user123\"}") ChangeUsernameBody body
    )
    {
        return appUserService.changeUsername(userId, body.newName());
    }

    private record UpdateLastTimestampBody(OffsetDateTime newTime)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "403", description = "Only AUTOMATION users permitted", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "User with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Change last card generation timestamp of a user.")
    @PatchMapping("/{userId}/cardGenerationTime")
    public AppUser updateLastGenerationTimestamp(
        @PathVariable @Parameter(description = "User ID", example = "3") Integer userId,
        @RequestBody @Parameter(description = "New last card generation timestamp",
            example = "{\"newTime\":\"2025-11-16T22:50:30+00:00\"}") UpdateLastTimestampBody body
    )
    {
        return appUserService.updateLastGenerationTimestamp(userId, body.newTime());
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Unauthenticated", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "403", description = "Only AUTOMATION users permitted", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "User with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Change last vote timestamp of a user.")
    @PatchMapping("/{userId}/voteTime")
    public AppUser updateLastVoteTimestamp(
        @PathVariable @Parameter(description = "User ID", example = "3") Integer userId,
        @RequestBody @Parameter(description = "New last cote timestamp",
            example = "{\"newTime\":\"2025-11-16T22:50:30+00:00\"}") UpdateLastTimestampBody body
    )
    {
        return appUserService.updateLastVoteTimestamp(userId, body.newTime());
    }

    private record CreateUserBody(String email, String name, String password)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = AppUser.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "409", description = "User with given email already exists.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "422",
        description = "Username cannot be null or blank and password must not be null and have at least 8 characters.", content =
        {
                @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
        })
    @Operation(summary = "Create a user.")
    @PostMapping("")
    public AppUser createUser(
        @RequestBody @Parameter(description = "User credentials",
            example = "{\"name\":\"zabix_user123\",\"email\":\"example.user@gmail.com\",\"password\":\"12345678\"}") CreateUserBody body
    )
    {
        return appUserService.createUser(body.email(), body.name(), body.password());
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
    @ApiResponse(responseCode = "404", description = "User with given ID doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "504", description = "Couldn't connect to card service to delete user's cards.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "jwtAuth")
    @Operation(summary = "Remove a user and all their cards.")
    @DeleteMapping("/{userId}")
    public Integer removeUser(
        @PathVariable @Parameter(description = "User ID", example = "3") Integer userId,
        @AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal
    )
    {
        return appUserService.removeUser(userId);
    }

    public record LoginResponse(String jwt, AppUser user)
    {
    }

    @ApiResponse(responseCode = "200", description = "Success", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponse.class))
    })
    @ApiResponse(responseCode = "400", description = "Bad input", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "401", description = "Missing authorization header or bad login credentials.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @ApiResponse(responseCode = "404", description = "User with given email doesn't exist.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @SecurityRequirement(name = "basicAuth")
    @Operation(summary = "Login a user.")
    @PostMapping("/login")
    public LoginResponse loginUser(@RequestHeader(value = "Authorization") String authorizationHeader)
    {
        if (authorizationHeader == null || authorizationHeader.isBlank())
        {
            throw new UnauthorizedException("No authorization header.");
        }

        String encodedHeader = authorizationHeader.replace("Basic ", "");
        UserLoginCredentials credentials = DataUtils.decodeLoginCredentials(encodedHeader);

        AppUser user = appUserService.getUserByEmail(credentials.email());

        String token = authService.login(credentials.email(), credentials.password());

        successfulLoginsCounter.increment();
        return new LoginResponse(token, user);
    }

    @ApiResponse(responseCode = "500", description = "Error for testing purposes.", content =
    {
            @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
    })
    @Operation(summary = "Throw an error for a demo.")
    @GetMapping("/throw-error")
    public String throwError()
    {
        throw new RuntimeException("This is a test error!");
    }
}
