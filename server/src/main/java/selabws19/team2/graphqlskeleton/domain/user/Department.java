package selabws19.team2.graphqlskeleton.domain.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Set;

/**
 * Entity representing users.
 * @author Christopher Kelter
 * @version 1.1
 */
@Entity
@SQLDelete(sql = "UPDATE DEPARTMENT SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
class Department {
    @Id
    @GeneratedValue
    private long id;

    private String name;
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean deleted;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.REMOVE, mappedBy = "department", fetch = FetchType.EAGER)
    private Set<User> users;


    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Department department = (Department) o;
        return id == department.id;
    }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }
}
