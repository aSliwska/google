package com.allegro.zabix.card.config;

import java.util.function.Supplier;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import com.allegro.zabix.card.data.AppUser;
import com.allegro.zabix.card.data.AppUser.UserRole;
import com.allegro.zabix.card.utils.AppUserRemoteService;

/**
 * Checks if user is an automation (or an admin).
 */
@Component
public class AutomationSecurity implements AuthorizationManager<RequestAuthorizationContext>
{
    private AppUserRemoteService appUserRemoteService;

    public AutomationSecurity(AppUserRemoteService appUserRemoteService)
    {
        this.appUserRemoteService = appUserRemoteService;
    }

    /**
     * Performs an authorization check.
     * 
     * @param authenticationSupplier
     *            must contain a JWT
     */
    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier, RequestAuthorizationContext context)
    {
        Authentication authentication = authenticationSupplier.get();
        return new AuthorizationDecision(isUserAutomationOrAdmin(authentication));
    }

    /**
     * @param authentication
     *            user's jwt
     * @return true if the user is authenticated and an automation or an admin;
     *         false otherwise
     */
    public boolean isUserAutomationOrAdmin(Authentication authentication)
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

        AppUser user;
        try
        {
            String userIdString = jwt.getClaimAsString("id");
            Integer userId = Integer.parseInt(userIdString);
            user = appUserRemoteService.getUserById(userId);
        }
        catch (Exception e)
        {
            return false;
        }

        // is the user an automation or an admin?
        return (user != null)
            && (user.getUserRole().equals(UserRole.AUTOMATION.name()) || user.getUserRole().equals(UserRole.ADMIN.name()));
    }
}
