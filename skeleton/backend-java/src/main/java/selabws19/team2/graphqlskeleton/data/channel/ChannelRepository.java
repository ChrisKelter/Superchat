package selabws19.team2.graphqlskeleton.data.channel;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.data.user.User;

public interface ChannelRepository extends JpaRepository<Channel, String> {
    Channel findFirstByName(String name);
    boolean existsByName(String name);
}
