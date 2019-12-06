package selabws19.team2.graphqlskeleton.infrastructure.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWTTokenUtil is responsible for performing JWT operations.
 * It makes use of the io.jsonwebtoken.Jwts for achieving this.
 * Source <a href="https://dzone.com/articles/spring-boot-security-json-web-tokenjwt-hello-world">dzone jwt</a>
 * @author Christopher Kelter
 */
@Component
public class JWTTokenUtil implements Serializable {
    private static final long serialVersionUID = -2550185165626007488L;

    @Value("${jwt.accesstoken.secret}")
    private String secret;

    @Value("${jwt.accesstoken.validity}")
    private int jwtValidity;

    /**
     * Retrieve username from JWT
     * @param token which contains username
     * @return String
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * Retrieve roles from JWT
     * @param token which contains roles
     * @return
     */
    public ArrayList<String> getRolesFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        return new ArrayList<String>(claims.get("roles", ArrayList.class));
    }

    /**
     * Retrieve expiration date from JWT
     * @param token which contains expiration date
     * @return Date
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * Retrieve specific data from JWT payload
     * @param token which contains data
     * @param claimsResolver of data to fetch: Claim::xxx
     * @param <T> Type of data
     * @return T
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Retrieves all claims from JWT
     * @param token which contains data
     * @return Claims
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    /**
     * Returns true if token has expired
     * @param token to check
     * @return Boolean
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * Generates and returns token for user
     * @param user data to add to token
     * @return String
     */
    public String generateToken(AuthUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles());
        return doGenerateToken(claims, user.getUsername());
    }

    /**
     * Generating and returning Token with given claims and specific expiration date
     * Sign the JWT using the HS512 alg and secret key
     * According to JWS Compact Serialization(https://tools.ietf.org/html/draft-ietf-jose-json-web-signature-41#section-3.1)
     * compaction of the JWT to a URL-safe string
     * @param claims to add to add
     * @param subject to add to token
     * @return String
     */
    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtValidity * 60 * 1000))
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * Validates JWT and return true if user and username of token is true
     * @param token to check
     * @param user to check if valid for token
     * @return Boolean
     */
    public Boolean validateToken(String token, String user) {
        final String username = getUsernameFromToken(token);
        return (username.equals(user) && !isTokenExpired(token));
    }
}
