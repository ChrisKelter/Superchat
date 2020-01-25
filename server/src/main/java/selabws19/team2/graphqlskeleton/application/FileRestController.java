package selabws19.team2.graphqlskeleton.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import selabws19.team2.graphqlskeleton.domain.storage.FileNotFoundException;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * RestController for downloading files
 * @author Christopher Kelter
 * @version 1.1
 */
@RestController
public class FileRestController {
    private static final Logger logger = LoggerFactory.getLogger(FileRestController.class);
    private final StorageService storageService;

    public FileRestController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/file/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
        Resource resource = null;
        try {
            resource = storageService.loadAsResource(fileName);
        } catch (FileNotFoundException e) {
            logger.error("Requested file not found!");
        }

        // Try to determine file's content type
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            logger.info("Could not determine file type.");
        }

        // Fallback to the default content type if type could not be determined
        if(contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
