package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenExpiredException;
import selabws19.team2.graphqlskeleton.domain.authentication.exception.RefreshTokenNonExistenceException;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthData;
import selabws19.team2.graphqlskeleton.domain.authentication.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.model.RefreshTokenDomain;
import selabws19.team2.graphqlskeleton.domain.authentication.repository.AuthUserRepository;
import selabws19.team2.graphqlskeleton.domain.authentication.util.RefreshTokenUtil;

@Service
public class AuthenticationService {
    @Autowired
    JWTAuthentication jwtAuthentication;

    @Autowired
    private RefreshTokenUtil refreshTokenService;

    @Autowired
    private AuthUserRepository authUserRepository;


    public AuthData authenticate(String username, String password) {
        try {
            String accessToken = jwtAuthentication.authenticateViaSpringSecurity(username, password);

            AuthUser user = authUserRepository.load(username);
            RefreshTokenDomain refreshToken = refreshTokenService.generateRefreshToken(user);
            return new AuthData(accessToken, refreshToken.getToken(), true);
        }

        catch (DisabledException | BadCredentialsException e) {
            return new AuthData(e.getMessage(), false);
        }
    }

    public AuthData refreshAccessToken(String token) {
        try {
            String accessToken = jwtAuthentication.generateNewAccessToken(token);
            return new AuthData(accessToken, token, true);
        }

        catch (RefreshTokenExpiredException | RefreshTokenNonExistenceException e) {
            return new AuthData(e.getMessage(), false);
        }
    }
}
