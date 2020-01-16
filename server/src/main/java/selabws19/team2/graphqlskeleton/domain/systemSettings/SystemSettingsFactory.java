package selabws19.team2.graphqlskeleton.domain.systemSettings;

import selabws19.team2.graphqlskeleton.domain.ModelFactory;

public class SystemSettingsFactory extends ModelFactory {

    public static SystemSettingsDTO createSystemSettingsDTO(SystemSettings systemSettings) {
        return create(systemSettings, SystemSettingsDTO.class);
    }

    public static SystemSettings createSystemSettingsEntity(SystemSettingsDTO systemSettingsDTO) {
        return create(systemSettingsDTO, SystemSettings.class);
    }
}
