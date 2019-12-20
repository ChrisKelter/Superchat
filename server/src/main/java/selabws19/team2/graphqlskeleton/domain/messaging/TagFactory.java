package selabws19.team2.graphqlskeleton.domain.messaging;


class TagFactory extends ModelFactory{
    private final UserFactory userFactory;

    public TagFactory(UserFactory userFactory) {
        this.userFactory= userFactory;
    }

    public TagDTO createDTO(Tag tag) {
        return create(tag, TagDTO.class);
    }

}
