package selabws19.team2.graphqlskeleton.application.resolver;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import selabws19.team2.graphqlskeleton.domain.messaging.TagService;

import java.util.Collection;

@Component
public class TagResolver implements GraphQLMutationResolver, GraphQLQueryResolver {

    private TagService tagService;

    public TagResolver(TagService tagService) { this.tagService= tagService; }

    public Collection<TagDTO> allTags() { return tagService.getAllTags(); }

    public Collection<TagDTO> allOriginTags() { return tagService.getAllOriginTags(); }

    public Collection<TagDTO> allAliasesForTag(TagDTO tag) { return tagService.getAliasesForTag(tag); }

    public TagDTO createTag(TagDTO tag) {
        return tagService.create(tag);
    }

    public boolean combineTags(TagDTO origin, TagDTO alias) { return tagService.combineTags(origin, alias); }
}
