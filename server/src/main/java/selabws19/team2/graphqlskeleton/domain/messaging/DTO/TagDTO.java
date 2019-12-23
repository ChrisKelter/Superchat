package selabws19.team2.graphqlskeleton.domain.messaging.DTO;


import lombok.EqualsAndHashCode;

@EqualsAndHashCode(of = "id")
public class TagDTO {
    private long id;
    private String name;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
