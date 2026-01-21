package com.allegro.zabix.user.config;

import java.util.function.Supplier;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import com.allegro.zabix.user.data.user.AppUser;
import com.allegro.zabix.user.data.user.AppUserRepository;
import com.allegro.zabix.user.data.user.AppUser.UserRole;

/**
 * Makes sure the user that wants to edit a resource owns that resource or is an
 * admin.
 * 
 * https://stackoverflow.com/questions/51712724/how-to-allow-a-user-only-access-their-own-data-in-spring-boot-spring-security
 */
@Component
public class UserSecurity implements AuthorizationManager<RequestAuthorizationContext>
{
    private AppUserRepository appUserRepository;

    public UserSecurity(AppUserRepository appUserRepository)
    {
        this.appUserRepository = appUserRepository;
    }

    /**
     * Performs an authorization check.
     * 
     * @param authenticationSupplier
     *            must contain a JWT
     * @param context
     *            must contain a path with a parameter "userId"
     */
    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier, RequestAuthorizationContext context)
    {
        String ownerId = context.getVariables().get("userId");
        Authentication authentication = authenticationSupplier.get();
        return new AuthorizationDecision(isUserAdminOrOwnerOfResource(authentication, ownerId));
    }

    /**
     * @param authentication
     *            user's jwt
     * @param cardIdString
     *            id of a card from endpoint's path, as a string
     * @return true if the user is authenticated and an admin or owns the resource
     *         they're editing; false otherwise
     */
    public boolean isUserAdminOrOwnerOfResource(Authentication authentication, String ownerIdString)
    {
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
            ownerId = Integer.parseInt(ownerIdString);
        }
        catch (Exception e)
        {
            return false;
        }

        // does the user own the resource?
        if (userId == ownerId)
        {
            return true;
        }

        AppUser user;
        try
        {
            user = appUserRepository.findById(userId).get();
        }
        catch (Exception e)
        {
            return false;
        }

        // is the user an admin?
        return user.getUserRole().equals(UserRole.ADMIN.name());
    }
}
