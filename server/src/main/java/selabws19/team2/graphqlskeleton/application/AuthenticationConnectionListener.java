
package selabws19.team2.graphqlskeleton.application;

import graphql.servlet.core.ApolloSubscriptionConnectionListener;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.util.JWTTokenUtil;

import java.util.Map;
import java.util.Optional;

/**
 * Needed to extract auth token from websocket message for subscriptions
 *
 * @see <a href="https://github.com/graphql-java-kickstart/samples/blob/master/subscription-with-authentication/src/main/java/subscription/AuthenticationConnectionListener.java">community sample by Michiel Oliemans</a>
 */
@Component
class AuthenticationConnectionListener implements ApolloSubscriptionConnectionListener {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationConnectionListener.class);

    private final JWTTokenUtil tokenUtil;

    public AuthenticationConnectionListener(JWTTokenUtil tokenUtil) {
        this.tokenUtil = tokenUtil;
    }

    public Optional<Object> onConnect(Object payload) {
        logger.debug("onConnect with payload {}", payload.getClass());
        String jwtToken = ((Map<String, String>) payload).get("authToken");
        if (jwtToken == null) {
            return Optional.empty();
        }
        logger.info("Token: {}", jwtToken);


        //TODO extract to method, as it is nearly the same in JWTInterceptor
        String username = null;
        String[] userRoles = null;

        try {
            username = tokenUtil.getUsernameFromToken(jwtToken);
            userRoles = tokenUtil.getRolesFromToken(jwtToken).toArray(new String[0]);
        } catch (IllegalArgumentException e) {
            logger.error("Unable to get JWT");
        } catch (ExpiredJwtException e) {
            logger.warn("JWT has expired");
        } catch (MalformedJwtException e) {
            logger.error("Authorization Bearer not well formatted");
        }

        Authentication auth = null;
        // validate token
        if (username != null && userRoles != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            //if token is valid configure Spring Security to manually set authentication
            if (tokenUtil.validateToken(jwtToken, username)) {
                Authentication authentication = new UsernamePasswordAuthenticationToken(username, null,
                        AuthorityUtils.createAuthorityList(userRoles));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.info("user authenticated");
                auth = SecurityContextHolder.getContext().getAuthentication();
                logger.info(auth.toString());
            }
        }


        if (auth != null) {
            return Optional.of(auth);
        }
        return Optional.empty();
    }
}
