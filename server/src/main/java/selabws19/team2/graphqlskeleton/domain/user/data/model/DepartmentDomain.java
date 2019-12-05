package selabws19.team2.graphqlskeleton.domain.user.data.model;

import java.util.Set;

public class DepartmentDomain {
    private long id;
    private String name;
    private Set<UserDomain> users;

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

    public Set<UserDomain> getUsers() {
        return users;
    }

    public void setUsers(Set<UserDomain> users) {
        this.users = users;
    }
}
