package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import selabws19.team2.graphqlskeleton.domain.user.UserRole;

/**
 * Util to retrieve information about current user from Spring Security Context
 *
 * @author Oskar Neuhuber
 */
class AuthUtil {

    /**
     * @return true if currently authenticated user has the channel editor role
     */
    static boolean isEditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream().anyMatch(o -> o.getAuthority().equals(UserRole.CHANNEL_EDITOR.name()));
    }

    /**
     * @return the currently authenticated user
     */
    static MessagingUser currentUser() {
        // Get Authenticated user directly from spring security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return new MessagingUser(authentication.getName());

        // get authenticated user from authentication Domain
        // return factory.toDomain(authenticationService.loadAuthenticatedUser());
    }
}
