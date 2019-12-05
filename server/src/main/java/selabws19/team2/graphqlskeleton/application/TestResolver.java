package selabws19.team2.graphqlskeleton.application;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.infrastructure.file.StorageService;
import selabws19.team2.graphqlskeleton.domain.email.Email;
import selabws19.team2.graphqlskeleton.domain.email.EmailService;

import javax.mail.MessagingException;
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

    @Autowired
    private EmailService emailService;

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

    public void sendTestMail() {
        Email email = new Email();
        email.setAddressTo("christopher@kelter.at");
        email.setSubject("Testmail");
        email.setContent("Dies ist eine Testemail gesendet von Spring Boot GraphQL");
        try {
            emailService.send(email);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
