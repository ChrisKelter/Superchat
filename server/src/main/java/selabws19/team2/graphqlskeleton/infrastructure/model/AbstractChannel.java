package selabws19.team2.graphqlskeleton.infrastructure.model;

import org.checkerframework.common.aliasing.qual.Unique;
import selabws19.team2.graphqlskeleton.domain2.user.User;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;

/**
 * Entity that represents a channel
 *
 * <a href ="https://thoughts-on-java.org/implement-soft-delete-hibernate">Soft deletion source</a>
 *
 * @author Oskar Neuhuber
 */
@MappedSuperclass
public abstract class AbstractChannel {
    @GeneratedValue
    @Id
    protected int id;
    private boolean deleted;


    @Unique
    private String name;

    @ManyToOne
    private User creator;

    public int getId() {
        return id;
    }

    public String getName(){
        return name;
    }

    public void rename(String name) {
        this.name = name;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }


    @Override
    public int hashCode() {
        return id;
    }
}
