package selabws19.team2.graphqlskeleton.domain.systemSettings;

import java.io.Serializable;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;

@Service
public class SystemSettingsService implements Serializable {

    private Logger logger = LoggerFactory.getLogger(SystemSettingsService.class);

    private final SystemSettingsRepository systemSettingsRepository;

    public SystemSettingsService(SystemSettingsRepository systemSettingsRepository) {
        this.systemSettingsRepository = systemSettingsRepository;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public SystemSettingsDTO update(SystemSettingsDTO toUpdate) {
       Optional<SystemSettings> setting = systemSettingsRepository.findById(toUpdate.getId());

       if(!setting.isPresent()){
           logger.warn("system setting does not exist");
           return null;
       }else{
           SystemSettings updatedSetting = setting.get();
           updatedSetting.setSupportedFileTypes(toUpdate.getSupportedFileTypes());
           updatedSetting.setMaxUploadSize(toUpdate.getMaxUploadSize());

           SystemSettings savedSetting = systemSettingsRepository.save(updatedSetting);
           logger.info("updated system setting with id'{}'", savedSetting.getId());

           return SystemSettingsFactory.createSystemSettingsDTO(savedSetting);
       }

    }

    //get system setting (only one possible)
    @PreAuthorize("isAuthenticated()")
    public SystemSettingsDTO get() {
        return SystemSettingsFactory.createSystemSettingsDTO(systemSettingsRepository.findAll().get(0));
    }
}
