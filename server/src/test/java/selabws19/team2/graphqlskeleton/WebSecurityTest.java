package selabws19.team2.graphqlskeleton;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.CoreMatchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * Class to test the WebSecurityConfig.
 *
 * @author Lukas Dötlinger
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class WebSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testStaticContentFound() throws Exception {
        this.mockMvc.perform(get("/superchat/index.html")).andExpect(status().isOk());
    }

    @Test
    public void testRouteSecurity() throws Exception {
        this.mockMvc.perform(get("/h2-console/")).andExpect(status().is(not(403)));
        this.mockMvc.perform(get("/subscriptions/")).andExpect(status().is(not(403)));
        this.mockMvc.perform(get("/file/")).andExpect(status().is(not(403)));
        this.mockMvc.perform(get("/graphql/")).andExpect(status().is(not(403)));

        this.mockMvc.perform(get("/test-forbidden/")).andExpect(status().isForbidden());
    }
}
