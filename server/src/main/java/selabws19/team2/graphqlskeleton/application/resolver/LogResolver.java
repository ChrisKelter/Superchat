package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.log.Log;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.log.LogService;

import java.util.Collection;

/**
 * Connects persistence-layer of Log-Domain to GraphQL.
 *
 * @author Lukas Dötlinger
 */
@Component
public class LogResolver implements GraphQLQueryResolver {

    private final LogService logService;

    public LogResolver(LogService logService) {
        this.logService = logService;
    }

    public Collection<Log> allLogs() {
        return logService.getAllLogs();
    }

    public Collection<Log> allLogsByEvent(LogEvent event) {
        return logService.getLogsByEvent(event);
    }

    public Collection<Log> allLogsByUsername(String username) {
        return logService.getLogsByUsername(username);
    }
}
