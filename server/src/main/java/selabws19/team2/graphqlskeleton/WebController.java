package selabws19.team2.graphqlskeleton;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * A Controller to serve static web content.
 * 
 * @author Lukas Dötlinger
 */
@Controller
public class WebController {

    @GetMapping("/")
    public String index() {
        return "index.html";
    }
 }