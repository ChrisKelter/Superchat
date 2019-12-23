package selabws19.team2.graphqlskeleton.domain.messaging;


import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;
import java.util.Set;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
class TagFactory extends ModelFactory{
    private final UserFactory userFactory;

    public TagFactory(UserFactory userFactory) {
        this.userFactory= userFactory;
    }

    public TagDTO createDTO(Tag tag) {
        return create(tag, TagDTO.class);
    }

    public Tag crateDomain(TagDTO tagDTO) {
        return create(tagDTO,Tag.class);
    }

    public Set<TagDTO> createDTOSet(Collection<Tag> tags) {
        return tags.stream().map(this::createDTO).collect(Collectors.toSet());
    }
}
