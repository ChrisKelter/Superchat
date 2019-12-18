package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.stereotype.Component;

/**
 * Util for manipulating and accessing the {@link AuthUser}
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
class AuthUserUtil {
    private final AuthUserRepository authUserRepository;

    public AuthUserUtil(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    /**
     * Save the {@link AuthUser}
     * @param authUser to save
     * @return saved {@link AuthUser}
     */
    public AuthUser save(AuthUser authUser) {
        return authUserRepository.save(authUser);
    }

    /**
     * Loads an {@link AuthUser} by its username
     * @param username of {@link AuthUser} to load
     * @return {@link AuthUser}
     */
    public AuthUser load(String username) {
        return authUserRepository.findFirstByUsername(username);
    }

}
