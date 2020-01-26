package selabws19.team2.graphqlskeleton.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.email.Email;
import selabws19.team2.graphqlskeleton.domain.email.EmailService;
import selabws19.team2.graphqlskeleton.domain.messaging.ChannelService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.ChannelDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.MessageDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.MessageService;
import selabws19.team2.graphqlskeleton.domain.user.UserDTO;
import selabws19.team2.graphqlskeleton.domain.user.UserService;

import javax.mail.MessagingException;
import java.util.List;
import java.util.Set;

/**
 * Scheduler which checks if for a user unread messages or unseen invitations to channels exists.
 * If some exists (messages or invitations), an email will send to the user in the respect of the user configuration.
 * @author Christopher Kelter
 * @version 1.1
 */
@Component
public class Scheduler {
    private final UserService userService;
    private final MessageService messageService;
    private final EmailService emailService;
    private final ChannelService channelService;

    public Scheduler(UserService userService, MessageService messageService, EmailService emailService, ChannelService channelService) {
        this.userService = userService;
        this.messageService = messageService;
        this.emailService = emailService;
        this.channelService = channelService;
    }

    /**
     * Checks daily if unseen messages or invitations are available
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void dailyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailDaily().forEach(this::sendMail);
    }

    /**
     * Checks weekly if unseen messages or invitations are available
     */
    @Scheduled(cron = "0 0 * * 1 ?")
    public void weeklyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailWeekly().forEach(this::sendMail);
    }

    /**
     * Checks monthly if unseen messages or invitations are available
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void monthlyMail() {
        grantAuthorityScheduler();
        userService.loadAllUsersEmailMonthly().forEach(this::sendMail);
    }


    /**
     * Sends the email to the user
     * @param user the email will be send to
     */
    private void sendMail(UserDTO user) {
        Set<MessageDTO> unreadMessages = messageService.getAllUnreadMessagesFromUser(user);
        Set<ChannelDTO> invitations = channelService.invitationsByUser(user);

        if (unreadMessages.size() > 0 || invitations.size() > 0) {
            Email email = new Email();
            email.setAddressTo(user.getEmail());
            email.setSubject(user.getEmailProperty() + " Reminder");
            email.setContent(generateUnreadMessagesMail(user, unreadMessages.size(), invitations.size()));

            try {
                emailService.send(email);
            } catch (MessagingException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Generates the email message
     * @param userDTO the email will be send to
     * @param numberOfUnreadMessages number of unread messages
     * @param numberOfInvitations number of invitations
     * @return email text
     */
    private String generateUnreadMessagesMail(UserDTO userDTO, long numberOfUnreadMessages, long numberOfInvitations) {
        return "Dear Mrs./Mr. " + userDTO.getFirstName() + " " + userDTO.getLastName() + "!<br><br>" +
                "We want to inform you that you have<br><br>" +
                "<b>" + numberOfUnreadMessages + " unread</b> messages<br>"+
                "<b>" + numberOfInvitations + "unresponsed</b> invitations<br><br>"+
                "Kind regards.<br><br>Please do not answer to this email, it has been created automatically.";
    }

    /**
     * Sets the security context for the scheduler to make requests to the domain services
     */
    private void grantAuthorityScheduler() {
        List<GrantedAuthority> grantedAuths = AuthorityUtils.commaSeparatedStringToAuthorityList("ADMIN,USER,CHANNEL_EDITOR");
        Authentication auth = new UsernamePasswordAuthenticationToken("scheduler", "scheduler", grantedAuths);
        SecurityContextHolder.getContext().setAuthentication(auth);

    }
 }
