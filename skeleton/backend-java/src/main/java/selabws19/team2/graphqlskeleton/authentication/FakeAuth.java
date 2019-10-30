package selabws19.team2.graphqlskeleton.authentication;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FakeAuth {
    /**
     * Configures a fake user with ADMIN privileges
     */
    public void authViaFakeUser() {
        List<GrantedAuthority> grantedAuths = AuthorityUtils.commaSeparatedStringToAuthorityList("ADMIN,TEACHER,PLAYER");
        Authentication auth = new UsernamePasswordAuthenticationToken("auth", null, grantedAuths);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    public void resetAuth() {
        SecurityContextHolder.getContext().setAuthentication(null);
    }
}
