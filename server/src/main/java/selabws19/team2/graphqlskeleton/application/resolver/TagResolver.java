package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.messaging.Tag;
import selabws19.team2.graphqlskeleton.domain.messaging.TagService;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;

import java.util.Collection;

@Component
public class TagResolver implements GraphQLMutationResolver, GraphQLQueryResolver {
    @Autowired
    private TagService tagService;

    public TagResolver(TagService tagService){ this.tagService= tagService; }

    public Collection<TagDTO> allTags() { return tagService.getAllTags();}

    public TagDTO createTag (TagDTO tag) {
        return tagService.create(tag);
    }
}
