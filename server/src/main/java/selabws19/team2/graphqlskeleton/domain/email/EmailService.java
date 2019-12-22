package selabws19.team2.graphqlskeleton.domain.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * Service for sending emails
 * @author Christopher Kelter
 * @version 1.0
 */
@Service
public class EmailService {
    private final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender emailSender;

    @Value("${mail.from}")
    private String mailFrom;

    public EmailService(JavaMailSender emailSender) {
        this.emailSender = emailSender;
    }

    /**
     * Sends email with content of {@link Email#content} to address {@link Email#addressTo}  with subject
     * {@link Email#subject}
     * @param email to send
     */
    public void send(Email email) throws MessagingException {
        try {
            MimeMessage mimeMessage = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, "utf-8");
            mimeMessage.setContent(email.getContent(), "text/html; charset=UTF-8");
            helper.setTo(email.getAddressTo());
            helper.setSubject(email.getSubject());
            helper.setFrom(mailFrom);

            emailSender.send(mimeMessage);
            logger.info("send email to '{}'", email.getAddressTo());
        } catch (MessagingException e) {
            logger.error("faild to send email to '{}'", email.getAddressTo());
            throw new MessagingException(e.getMessage());
        }
    }
}
