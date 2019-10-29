package selabws19.team2.graphqlskeleton.authentication;


import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import selabws19.team2.graphqlskeleton.data.user.User;
import selabws19.team2.graphqlskeleton.data.user.UserService;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * For any incoming request, this Filter class gets executed.
 * It checks if the request has a valid JWT token.
 * If it has a valid JWT Token, then it sets the authentication in context to
 * specify that the current user is authenticated.
 * Source: https://dzone.com/articles/spring-boot-security-json-web-tokenjwt-hello-world
 * @author Christopher Kelter
 */
@Component
public class JWTRequestFilter extends OncePerRequestFilter {
    @Autowired
    private UserService userService;

    @Autowired
    private JWTTokenUtil tokenUtil;

    private final Logger logger = LoggerFactory.getLogger(JWTRequestFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String requestTokenHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;


        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);

            try {
                username = tokenUtil.getUsernameFromToken(jwtToken);
            }

            catch (IllegalArgumentException e) {
                logger.error("Unable to get JWT");
            }

            catch (ExpiredJwtException e) {
                logger.error("JWT has expired");
            }

            catch (MalformedJwtException e) {
                logger.error("Authorization Bearer not well formatted");
            }
        }

        else {
            String msg = requestTokenHeader == null ? "Authorization not found in header" : "JWT Token does not begin with 'Bearer '";
            logger.info(msg);
        }

        // validate token
        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // use auth fake with ADMIN privileges to get user Data
            authViaFakeUser();
            User user = userService.getUserByUsername(username);
            SecurityContextHolder.getContext().setAuthentication(null); //remove fake auth user

            //if token is valid configure Spring Security to manually set authentication
            if (tokenUtil.validateToken(jwtToken, username)) {
                Authentication authentication = new UsernamePasswordAuthenticationToken(user.getUsername(), null,
                        AuthorityUtils.createAuthorityList(user.getRolesStringArray()));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Configures a fake user with ADMIN privileges
     */
    private void authViaFakeUser() {
        List<GrantedAuthority> grantedAuths = AuthorityUtils.commaSeparatedStringToAuthorityList("ADMIN,TEACHER,PLAYER");
        Authentication auth = new UsernamePasswordAuthenticationToken("login", null, grantedAuths);
        SecurityContextHolder.getContext().setAuthentication(auth);

    }
}
