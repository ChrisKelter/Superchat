package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Integer> {
}
