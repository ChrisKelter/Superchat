package selabws19.team2.graphqlskeleton.domain;


import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import selabws19.team2.graphqlskeleton.config.PartTestImpl;
import selabws19.team2.graphqlskeleton.domain.storage.FileNotFoundException;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext
public class StorageTest {
    @Autowired
    private StorageService storageService;

    @Test
    public void deleteFileFailed() {
        Assertions.assertThrows(IOException.class, () -> {
            storageService.delete("fileDoesNotExists0.txt");
        });
    }

    @Test
    @DirtiesContext
    public void deleteFile() {
        Assertions.assertDoesNotThrow(this::saveFileWithoutService);
        Assertions.assertDoesNotThrow(() -> {
            storageService.delete("test.txt");
        });
    }

    @Test
    @DirtiesContext
    public void loadFile() {
        Assertions.assertDoesNotThrow(this::saveFileWithoutService);
        Path file = storageService.load("test.txt");
        Assert.assertNotNull("loaded file should not be null", file);
    }

    @Test
    @DirtiesContext
    public void storeFileFailed() {
        Assertions.assertThrows(NullPointerException.class, () -> {
            String name = storageService.store(new PartTestImpl("TEST", null));
        });
    }

    @Test
    @DirtiesContext
    public void storeFile() {
        String content = "THIS IS THE CONTENT OF THE FILE TO STORE";
        PartTestImpl partTest = new PartTestImpl("TEST.tmp", content.getBytes());
        final String[] savedName = new String[1];
        Assertions.assertDoesNotThrow(() -> {
            savedName[0] = storageService.store(partTest);
        });

        Assert.assertNotNull("name of saved file should not be null", savedName[0]);
    }

    @Test
    @DirtiesContext
    public void loadAsResource() {
        Assertions.assertDoesNotThrow(this::saveFileWithoutService);
        Assertions.assertDoesNotThrow(() -> {
            Resource resource = storageService.loadAsResource("test.txt");
            Assert.assertNotNull("loaded resource [file] should not be null", resource);
        });
    }

    @Test
    @DirtiesContext
    public void loadAsResourceFailed() {
        Assertions.assertThrows(FileNotFoundException.class, () -> {
            Resource resource = storageService.loadAsResource("hahahha-not-ex.txt");
        });
    }


    private void saveFileWithoutService() throws IOException {
        Path path = Paths.get("upload-dir/test.txt");
        Path file = Files.write(path, "TEXT".getBytes());
    }
}
