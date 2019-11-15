package selabws19.team2.graphqlskeleton.data;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import javax.annotation.PostConstruct;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class StorageService {
    @Value("${storage.location}")
    private String rootLocationString;

    @Value("${storage.init.delete}")
    private boolean initDelete;

    private Path rootLocation;

    @PostConstruct
    public void postInit() {
        this.rootLocation = Paths.get(rootLocationString);
    }

    public String store(Part part) throws IOException {
        System.out.println(part.getSubmittedFileName());
        String filename = FilenameUtils.getBaseName(part.getSubmittedFileName());
        String extension = FilenameUtils.getExtension(part.getSubmittedFileName());
        Path file = Files.createTempFile(rootLocation, filename + "-", "." + extension);

        InputStream input = part.getInputStream();
        Files.copy(input, file, StandardCopyOption.REPLACE_EXISTING);
        return file.getFileName().toString();
    }

    public Path load(String filename) {
        return this.rootLocation.resolve(filename);
    }

    public void delete(String filename) throws IOException {
        Files.delete(rootLocation.resolve(filename));
    }

    public void deleteAll() {
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
    }

    public void initStorageService() throws IOException {
        if (initDelete) {
            deleteAll();
        }

        Files.createDirectories(rootLocation);
    }
}
