package selabws19.team2.graphqlskeleton.data.channel;

import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.*;
import java.util.Set;

@Entity
public class Channel {
    @Id
    @Column(length = 20)
    private String name;

    @ManyToOne
    private User creator;

    @ManyToMany
    private Set<User> users;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }
}
