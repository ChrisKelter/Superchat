package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.checkerframework.common.aliasing.qual.Unique;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Abstract Entity that represents a Channel and SubChannel
 *
 * Is implemented either by Channel or SubChannel
 *
 * <a href ="https://thoughts-on-java.org/implement-soft-delete-hibernate">Soft deletion source</a>
 *
 * @author Oskar Neuhuber
 */
@Getter
@Setter
@Entity
@Where(clause = "deleted = false")

@SQLDelete(sql = "UPDATE MESSAGING_CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
abstract class MessagingChannel {
    @GeneratedValue
    @Id
    protected int id;

    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean deleted;

    @Unique
    private String name;

    private MessagingUser creator;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "channel")
    private Set<Message> messages = new LinkedHashSet<>();

    protected abstract Collection<MessagingUser> getModerators();
    protected abstract Collection<MessagingUser> getUsers();
    protected abstract Boolean getIsBlocked();
    protected abstract Boolean getIsPublic();


    public boolean hasMember(MessagingUser user){
        return getUsers().contains(user);
    }

    public boolean hasModerator(MessagingUser user) {
        return getModerators().contains(user);
    }

    public boolean mayWrite(MessagingUser user) {
        return getIsPublic() || hasMember(user) || hasModerator(user);
    }

}
