package selabws19.team2.graphqlskeleton.graphql;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.StorageService;

import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;

/**
 * TestResolver is just a Query and MutationResolver for tests
 * @author Christopher Kelter
 * @version 1.0
 */
@Component
public class TestResolver implements GraphQLMutationResolver, GraphQLQueryResolver {
    @Autowired
    private StorageService storageService;

    public Boolean testMultiFilesUpload(List<Part> parts, DataFetchingEnvironment env) {
        // get file parts from DataFetchingEnvironment, the parts parameter is not use
        List<Part> attachmentParts = env.getArgument("files");
        int i = 1;
        for (Part part : attachmentParts) {
            try {
                storageService.store(part);
            } catch (IOException e) {
                e.printStackTrace();
            }
            i++;
        }
        return true;

    }
}
