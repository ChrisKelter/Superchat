package selabws19.team2.graphqlskeleton.domain.user;

import java.util.Set;

public class DepartmentDTO {
    private long id;
    private String name;
    private Set<UserDTO> users;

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

    public Set<UserDTO> getUsers() {
        return users;
    }

    public void setUsers(Set<UserDTO> users) {
        this.users = users;
    }
}
