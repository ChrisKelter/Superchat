package selabws19.team2.graphqlskeleton.domain.log;


import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


/**
 * Class to test the functionality of the log-domain.
 *
 * @author Lukas Dötlinger
 */
@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LogDomainTest {

    @Autowired
    private LogService logService;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    public void logCreatesEntryInDatabase() {
        final int initialSize = logService.getAllLogs().size();
        logService.log("admin", LogEvent.LOGIN, "Logged in.");
        logService.log("admin", LogEvent.LOGOUT, "Logged in.");
        assertThat(initialSize, is(logService.getAllLogs().size() - 2));
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    public void getLogs() {
        logService.log("user1", LogEvent.LOGIN, "Logged in.");
        logService.log("user1", LogEvent.MESSAGE_DELETE, "Deleted message x.");
        logService.log("user1", LogEvent.CHANNEL_DELETE, "Deleted channel y.");
        logService.log("user1", LogEvent.LOGOUT, "Logged out.");

        assertThat(logService.getAllLogs(), is(notNullValue()));
        assertThat(logService.getLogsByEvent(LogEvent.LOGIN).size(), is(greaterThanOrEqualTo(1)));
        assertThat(logService.getLogsByEvent(LogEvent.LOGOUT).size(), is(greaterThanOrEqualTo(1)));
        assertThat(logService.getLogsByUsername("user1").size(), is(greaterThanOrEqualTo(4)));
    }
}
