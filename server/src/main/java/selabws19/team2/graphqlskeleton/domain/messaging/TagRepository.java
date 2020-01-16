package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag,Long> {
   Tag findByName (String name);
}
