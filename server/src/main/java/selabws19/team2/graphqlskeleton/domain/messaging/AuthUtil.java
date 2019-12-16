package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.security.core.context.SecurityContextHolder;

class AuthUtil {

    /**
     * @return true if currently authenticated user has the channel editor role
    */
    static boolean isEditor() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream().anyMatch(o -> o.getAuthority().equals("CHANNEL_MANAGER"));
    }
}
