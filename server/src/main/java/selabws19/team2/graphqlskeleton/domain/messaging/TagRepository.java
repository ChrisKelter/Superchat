package selabws19.team2.graphqlskeleton.domain.messaging;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
interface TagRepository extends JpaRepository<Tag,Long> {

   Tag findByName (String name);

   Collection<Tag> findTagsByIsAlias (boolean alias);

   Collection<Tag> findTagsByAliasOf (Long aliasOf);
}
