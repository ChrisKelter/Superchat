package selabws19.team2.graphqlskeleton.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import selabws19.team2.graphqlskeleton.infrastructure.file.StorageService;

/**
 * Configuration to initialize {@link StorageService}
 */
@Configuration
public class StorageConfig {
    @Bean
    CommandLineRunner init(StorageService storageService) {
        return (args) -> {
            storageService.initStorageService();
        };
    }

}
