package selabws19.team2.graphqlskeleton.domain.storage;

import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import javax.annotation.PostConstruct;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Service for storing, retrieving and deleting files
 * @author Christopher Kelter
 * @version 1.0
 */
@Service
public class StorageService {
    private final Logger logger = LoggerFactory.getLogger(StorageService.class);

    @Value("${storage.location}")
    private String rootLocationString;

    @Value("${storage.init.delete}")
    private boolean initDelete;

    private Path rootLocation;

    @PostConstruct
    public void postInit() {
        this.rootLocation = Paths.get(rootLocationString);
    }

    /**
     * Stores a new file in {@link StorageService#rootLocation} and returns stored name
     * @param part is file to store
     * @return String
     * @throws IOException something is wrong
     */
    public String store(Part part) throws IOException {
        String filename = FilenameUtils.getBaseName(part.getSubmittedFileName());
        String extension = FilenameUtils.getExtension(part.getSubmittedFileName());
        Path file = Files.createTempFile(rootLocation, filename + "-", "." + extension);

        InputStream input = part.getInputStream();
        Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);
        logger.info("Stored new file '{}'", file.getFileName().toString());
        return file.getFileName().toString();
    }

    /**
     * Loads file from  {@link StorageService#rootLocation}
     * @param filename of file to load
     * @return Path
     */
    public Path load(String filename) {
        return this.rootLocation.resolve(filename);
    }

    public Resource loadAsResource(String fileName) throws FileNotFoundException {
        try {
            Path filePath = this.rootLocation.resolve(fileName);
            Resource resource = new UrlResource(filePath.toUri());
            if(resource.exists()) {
                return resource;
            } else {
                throw new FileNotFoundException("File not found " + fileName);
            }
        } catch (MalformedURLException e) {
            throw new FileNotFoundException("File not found " + fileName);
        }
    }

    /**
     * Deletes file from {@link StorageService#rootLocation}
     * @param filename of file to delete
     * @throws IOException something is wrong
     */
    public void delete(String filename) throws IOException {
        Files.delete(rootLocation.resolve(filename));
        logger.info("Deleted file '{}'", filename);
    }

    /**
     * Deletes all files from {@link StorageService#rootLocation}
     */
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
        logger.info("Deleted all files in '{}'", this.rootLocationString);
    }

    /**
     * Initialize {@link StorageService} and deletes all files form {@link StorageService#rootLocation} if
     * {@link StorageService#initDelete} is set to true and creates the directory {@link StorageService#rootLocation}
     * if it does not exist
     * @throws IOException
     */
    public void initStorageService() throws IOException {
        if (initDelete) {
            deleteAll();
        }

        Files.createDirectories(rootLocation);
        logger.info("Initialized StorageService");
    }
}
