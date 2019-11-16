package selabws19.team2.graphqlskeleton.data.channel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface SubChannelRepository extends JpaRepository<SubChannel, Integer> {
    SubChannel findFirstByChannelIdAndName(int channelId, String name);

    boolean existsByChannelIdAndName(int channelId, String name);

    Set<SubChannel> findAllByChannelId(int channelID);
}
