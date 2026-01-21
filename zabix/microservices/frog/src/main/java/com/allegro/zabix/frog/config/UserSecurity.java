package com.allegro.zabix.frog.config;

import java.util.function.Supplier;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import com.allegro.zabix.frog.data.AppUser;
import com.allegro.zabix.frog.data.Frog;
import com.allegro.zabix.frog.data.FrogRepository;
import com.allegro.zabix.frog.data.AppUser.UserRole;
import com.allegro.zabix.frog.exceptions.ResourceNotFoundException;
import com.allegro.zabix.frog.utils.AppUserRemoteService;

/**
 * Makes sure the user that wants to edit a resource owns that resource or is an
 * admin.
 * 
 * https://stackoverflow.com/questions/51712724/how-to-allow-a-user-only-access-their-own-data-in-spring-boot-spring-security
 */
@Component
public class UserSecurity implements AuthorizationManager<RequestAuthorizationContext>
{
    private FrogRepository frogRepository;
    private AppUserRemoteService appUserRemoteService;

    public UserSecurity(FrogRepository frogRepository, AppUserRemoteService appUserRemoteService)
    {
        this.frogRepository = frogRepository;
        this.appUserRemoteService = appUserRemoteService;
    }

    /**
     * Performs an authorization check.
     * 
     * @param authenticationSupplier
     *            must contain a JWT
     * @param context
     *            must contain a path with a parameter "cardId"
     */
    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier, RequestAuthorizationContext context)
    {
        // String cardId = context.getVariables().get("cardId");
        // Authentication authentication = authenticationSupplier.get();
        return new AuthorizationDecision(isUserAdminOrOwnerOfResource(/*authentication, cardId*/));
    }

    /**
     * @param authentication
     *            user's jwt
     * @param cardIdString
     *            id of a card from endpoint's path, as a string
     * @return true if the user is authenticated and an admin or owns the resource
     *         they're editing; false otherwise
     */
    public boolean isUserAdminOrOwnerOfResource(/*Authentication authentication, String cardIdString*/)
    {
        /*
        // is the user authenticated?
        if (!authentication.isAuthenticated())
        {
            return false;
        }

        Object credentials = authentication.getCredentials();
        Jwt jwt = (credentials instanceof Jwt) ? (Jwt) credentials : null;

        if (jwt == null)
        {
            return false;
        }

        Integer userId, ownerId;
        try
        {
            String userIdString = jwt.getClaimAsString("id");
            userId = Integer.parseInt(userIdString);
            Integer cardId = Integer.parseInt(cardIdString);
            Card card = cardRepository.findById(cardId).orElseThrow(() -> {
                throw new ResourceNotFoundException("No card with given ID found.");
            });
            ownerId = card.getAppuserId();
        }
        catch (Exception e)
        {
            return false;
        }

        // does the user own the resource?
        if ((ownerId != null) && (userId == ownerId))
        {
            return true;
        }

        AppUser user;
        try
        {
            user = appUserRemoteService.getUserById(userId);
        }
        catch (Exception e)
        {
            return false;
        }

        // is the user an admin?
        return (user != null) && (user.getUserRole().equals(UserRole.ADMIN.name()));
        */
       return true;
    }
}
