package selabws19.team2.graphqlskeleton.domain.messaging;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TagResolver implements GraphQLQueryResolver {
    @Autowired
    private TagService tagService;

    public TagResolver(TagService tagService){ this.tagService= tagService; }

    public List<Tag> allTags() { return new ArrayList<>(tagService.getAllTags()); }

}
