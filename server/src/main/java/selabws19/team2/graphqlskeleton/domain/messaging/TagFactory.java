package selabws19.team2.graphqlskeleton.domain.messaging;


import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.messaging.DTO.TagDTO;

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
}
