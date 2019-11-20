package selabws19.team2.graphqlskeleton.data.channel;

import org.checkerframework.common.aliasing.qual.Unique;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import selabws19.team2.graphqlskeleton.data.message.Message;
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
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
public class Channel {
    @GeneratedValue
    @Id
    private int id;

    @Unique
    private String name;

    @ManyToOne
    private User creator;

    @ManyToMany(fetch=FetchType.EAGER)
    private Set<User> moderators;

    private boolean deleted;

    private boolean isPublic;

    @ManyToMany(fetch=FetchType.EAGER)
    private Set<User> users;

    @OneToMany(fetch=FetchType.EAGER)
    private Set<Message> messages;

    public int getId() {
        return id;
    }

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

    public boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public Set<Message> getMessages() {
        return messages;
    }

    public void setMessages(Set<Message> messages) {
        this.messages = messages;
    }
}
