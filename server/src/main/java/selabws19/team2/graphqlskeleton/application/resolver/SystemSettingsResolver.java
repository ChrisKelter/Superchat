package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.systemSettings.SystemSettingsDTO;
import selabws19.team2.graphqlskeleton.domain.systemSettings.SystemSettingsService;

@Component
public class SystemSettingsResolver implements GraphQLMutationResolver, GraphQLQueryResolver {

    private final SystemSettingsService systemSettingsService;

    public SystemSettingsResolver(SystemSettingsService systemSettingsService) {
        this.systemSettingsService = systemSettingsService;
    }

    public SystemSettingsDTO updateSystemSettings(SystemSettingsDTO toUpdate) {
        return systemSettingsService.update(toUpdate);
    }

    public SystemSettingsDTO getSystemSettings() {
        return systemSettingsService.get();
    }
}
