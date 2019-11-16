package selabws19.team2.graphqlskeleton.data.channel;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChannelRepository extends JpaRepository<Channel, Integer> {
    Channel findFirstByName(String name);
    boolean existsByName(String name);
}
