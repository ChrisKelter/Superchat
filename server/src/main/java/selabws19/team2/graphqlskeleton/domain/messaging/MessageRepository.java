package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Set;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    Set<Message> findAllByCreatorIsNotAndChannel(MessagingUser user, Channel channel);
}
