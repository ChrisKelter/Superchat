package selabws19.team2.graphqlskeleton.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.email.Email;
import selabws19.team2.graphqlskeleton.domain.email.EmailService;
import selabws19.team2.graphqlskeleton.domain.log.LogEvent;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.MessageService;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import javax.mail.MessagingException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

@Component
public class Scheduler {
    private final UserService userService;
    private final MessageService messageService;
    private final EmailService emailService;

    public Scheduler(UserService userService, MessageService messageService, EmailService emailService) {
        this.userService = userService;
        this.messageService = messageService;
        this.emailService = emailService;
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void dailyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailDaily().forEach(this::sendMail);
    }

    @Scheduled(cron = "0 0 * * 1 ?")
    public void weeklyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailWeekly().forEach(this::sendMail);
    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void monthlyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailMonthly().forEach(this::sendMail);
    }

    private void sendMail(UserDTO user) {
        Set<MessageDTO> unreadMessages = messageService.getAllUnreadMessagesFromUser(user);

        Email email = new Email();
        email.setAddressTo(user.getEmail());
        email.setSubject(user.getEmailProperty() + " Reminder");
        email.setContent(generateUnreadMessagesMail(user, unreadMessages.size()));

        try {
            emailService.send(email);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    private String generateUnreadMessagesMail(UserDTO userDTO, long numberOfUnreadMessages) {
        return "Dear Mrs./Mr. " + userDTO.getFirstName() + " " + userDTO.getLastName() + "!<br><br>" +
                "We want to inform you that you have<br><br>" +
                "<b>" + numberOfUnreadMessages + " unread</b> messages<br><br>"+
                "Kind regards.<br><br>Please do not answer to this email, it has been created automatically.";
    }

    private void grantAuthorityScheduler() {
        List<GrantedAuthority> grantedAuths = AuthorityUtils.commaSeparatedStringToAuthorityList("ADMIN,TEACHER,PLAYER");
        Authentication auth = new UsernamePasswordAuthenticationToken("scheduler", "scheduler", grantedAuths);
        SecurityContextHolder.getContext().setAuthentication(auth);

    }
 }
