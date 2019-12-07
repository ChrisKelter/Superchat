package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.SubChannel;

import java.util.Set;

public interface SubChannelJpaRepository extends JpaRepository<SubChannel, Integer> {
    SubChannel findFirstByChannelIdAndName(int channelId, String name);

    boolean existsByChannelIdAndName(int channelId, String name);

    Set<SubChannel> findAllByChannelId(int channelID);
}
