package selabws19.team2.graphqlskeleton.data.tag;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag,Long> {
   Tag findByName (String Text);
}
