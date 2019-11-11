package selabws19.team2.graphqlskeleton.data.channel;

import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.*;
import java.util.Set;

/**
 * Entity that represents a channel
 *
 * <a href ="https://thoughts-on-java.org/implement-soft-delete-hibernate">Soft deletion source</a>
 * @author Oskar Neuhuber
 */
@Entity
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE name = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
public class Channel {
    @Id
    @Column(length = 20)
    private String name;

    @ManyToOne
    private User creator;

    @ManyToMany
    private Set<User> moderators;

    private boolean deleted;

    private boolean isPublic;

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

    public Set<User> getModerators() {
        return moderators;
    }

    public void setModerators(Set<User> moderators) {
        this.moderators = moderators;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }
}
