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

    private SystemSettingsDTO systemSettings;


    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void updateSettings(){
        this.systemSettings= systemSettingsService.get();
        String type1=".xml";
        String type2=".html";

        Set<String> filetypes= new HashSet<>();
        filetypes.add(type1);
        filetypes.add(type2);

        this.systemSettings.setChosenFileTypes(filetypes);
        this.systemSettings.setMaxUploadSize(100);

        SystemSettings sysSettings= SystemSettingsFactory.createSystemSettingsEntity(this.systemSettings);
        SystemSettingsDTO testDTO= SystemSettingsFactory.createSystemSettingsDTO(sysSettings);
        SystemSettingsDTO updated = systemSettingsService.update(this.systemSettings);

        assertNotNull(updated);
        assertNotNull(sysSettings);
        assertEquals(updated.getMaxUploadSize(),100);
    }

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMIN"})
    void updateNotExistingSettings(){
        SystemSettingsDTO systemSettingsDTO= systemSettingsService.get();
        long id=-5;
        systemSettingsDTO.setId(id);
        SystemSettingsDTO updated= systemSettingsService.update(systemSettingsDTO);
        assertNull(updated);
    }

    @Test
    @WithMockUser(username = "user1", authorities = {"CHANNEL_EDITOR"})
    void getallSupportedFileTypes(){
        SystemSettingsDTO systemSettingsDTO= systemSettingsService.get();
        assertNotNull(systemSettingsDTO);
    }

}
