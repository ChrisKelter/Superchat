package selabws19.team2.graphqlskeleton.domain.user;

/**
 * Representing the DTO of {@link Department}
 * @author Christopher Kelter
 * @version 1.0
 */
public class DepartmentDTO {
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
