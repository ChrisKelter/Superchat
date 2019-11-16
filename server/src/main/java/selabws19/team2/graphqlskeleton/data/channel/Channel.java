package selabws19.team2.graphqlskeleton.data.channel;

import org.checkerframework.common.aliasing.qual.Unique;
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
 *
 * @author Oskar Neuhuber
 */
@MappedSuperclass
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
public abstract class Channel {
    @GeneratedValue
    @Id
    private int id;

    @Unique
    private String name;

    @ManyToOne
    private User creator;

    boolean deleted;

    abstract Set<User> getUsers();
    abstract Set<User> getModerators();
    abstract boolean isPublic();

    public int getId() {
        return id;
    }

    public String getName(){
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


}
