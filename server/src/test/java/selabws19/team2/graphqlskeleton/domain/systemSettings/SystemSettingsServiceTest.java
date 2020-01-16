package selabws19.team2.graphqlskeleton.domain.systemSettings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@RunWith(SpringRunner.class)
@DirtiesContext
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SystemSettingsServiceTest {

    @Autowired
    private SystemSettingsService systemSettingsService;

    @Autowired
    private SystemSettingsRepository systemSettingsRepository;

    private SystemSettings systemSettings;

    @BeforeEach
    public void init(){
        String type1 =".png";
        String type2 =".jpeg";
        Set<String> filetypes= new HashSet<>();
        filetypes.add(type1);
        filetypes.add(type2);
        SystemSettings system= new SystemSettings();
        system.setMaxUploadSize(10);
        system.setSupportedFileTypes(filetypes);
        system.setChosenFileTypes(filetypes);
        this.systemSettings = systemSettingsRepository.save(system);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void updateSettings(){
        String type1=".xml";
        String type2=".html";

        Set<String> filetypes= new HashSet<>();
        filetypes.add(type1);
        filetypes.add(type2);

        this.systemSettings.setChosenFileTypes(filetypes);
        this.systemSettings.setMaxUploadSize(100);

        SystemSettingsDTO systemSettingsDTO= SystemSettingsFactory.createSystemSettingsDTO(this.systemSettings);
        SystemSettings sysSettings= SystemSettingsFactory.createSystemSettingsEntity(systemSettingsDTO);
        SystemSettingsDTO updated = systemSettingsService.update(systemSettingsDTO);

        assertNotNull(updated);
        assertNotNull(sysSettings);
        assertNotEquals(updated.getMaxUploadSize(),10);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void updateNotExistingSettings(){
        long id=-5;
        this.systemSettings.setId(id);
        SystemSettingsDTO updated= systemSettingsService.update(SystemSettingsFactory.createSystemSettingsDTO(this.systemSettings));
        assertNull(updated);
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getallSupportedFileTypes(){
        SystemSettingsDTO systemSettingsDTO= systemSettingsService.get();
        assertNotNull(systemSettingsDTO);
    }

}
