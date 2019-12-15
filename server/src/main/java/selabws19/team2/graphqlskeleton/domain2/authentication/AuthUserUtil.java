package selabws19.team2.graphqlskeleton.domain2.authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
class AuthUserUtil {
    private final AuthUserRepository authUserRepository;

    public AuthUserUtil(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    public AuthUser save(AuthUser authUser) {
        return authUserRepository.save(authUser);
    }

    public AuthUser load(String username) {
        return authUserRepository.findFirstByUsername(username);
    }

}
