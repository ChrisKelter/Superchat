package selabws19.team2.graphqlskeleton.util;


import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Date;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
public class JWTTokenUtilTest {
    // token is valid till 27. Mar 2023 22:28
    // roles: ADMIN, CHANNEL_USER, USER
    private String wrongSignature = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkFETUlOIiwiQ0hBTk5FTF9FRElUT1IiLCJVU0VSIl0sImV4cCI6MTY3OTk0ODkyOCwiaWF0IjoxNTc5OTQ3MTI4fQ.1IqyUD_BpvFeS3sCXW7cDVdG0jepupOTfEQKOlDw3At5oeXwTclcu5xNZBg3nV-JzP-i5SAyYijYXFitcGXgww";
    // token is valid till 26. Jul 2020 00:50
    // roles: ADMIN, CHANNEL_USER, USER
    private String validToken = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkFETUlOIiwiQ0hBTk5FTF9FRElUT1IiLCJVU0VSIl0sImV4cCI6MTU5NTcxNzQyNywiaWF0IjoxNTc5OTQ5NDI3fQ.9bft4PhQjZ0_r1aZQTVKS0H4opUMwbeUT8KjamTitcBsxE8cWtJi8xRgNBRpZREPZGL0zVwRR82do48SGyzkZQ";
    // token is valid till 25. Jan 2020 11:54
    private String expiredToken = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkNIQU5ORUxfRURJVE9SIiwiQURNSU4iLCJVU0VSIl0sImV4cCI6MTU3OTk0OTY1MiwiaWF0IjoxNTc5OTQ5NTkyfQ.DC4wh8mIsoanydEuIScNNhYrb_5qr0xJOWm2zdw48oy74vvaUCaTJAH-H_umFHhVYMURACZEE03JxnqFR__Oqw";

    @Autowired
    private JWTTokenUtil jwtTokenUtil;

    @Test
    public void getUsernameFromToken() {
        String username = jwtTokenUtil.getUsernameFromToken(validToken);
        Assert.assertNotNull("loaded username should not be null", username);
    }

    @Test
    public void getRolesFromToken() {
        ArrayList<String> roles = jwtTokenUtil.getRolesFromToken(validToken);
        Assert.assertNotNull("loaded roles should not be null", roles);
        Assert.assertEquals("number of loaded roles should be tree", 3, roles.size());
    }

    @Test
    public void getExpirationDateFromToken() {
        Date date = jwtTokenUtil.getExpirationDateFromToken(validToken);
        Assert.assertNotNull("expire date should not be null", date);
    }

    @Test
    public void checkIfTokenIsExpired() {
        boolean check = jwtTokenUtil.validateToken(validToken, "admin");
        Assert.assertTrue("token should be valid", check);

        Assertions.assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> {
            boolean wrong = jwtTokenUtil.validateToken(expiredToken, "admin");
            Assert.assertFalse("token should be not valid", wrong);
        });
    }


    @Test
    public void wrongSignature() {
        Assertions.assertThrows(io.jsonwebtoken.SignatureException.class, () -> {
            jwtTokenUtil.getUsernameFromToken(wrongSignature);
        });
    }
}
