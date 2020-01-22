package selabws19.team2.graphqlskeleton.domain.messaging;

import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import java.util.Collection;

/**
 * Represents a SubChannel in the MessagingDomain
 * The  SubChannel gets its properties from the parent channel and has its own messages
 *
 * @author Oskar Neuhuber
 */
@Entity
@Where(clause = "deleted = false")
@SQLDelete(sql = "UPDATE MESSAGING_CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
class SubChannel extends MessagingChannel {

    @ManyToOne
    private Channel parent;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SubChannel channel = (SubChannel) o;

        return id == channel.id;
    }

    @Override
    protected Collection<MessagingUser> getModerators() {
        return parent.getModerators();
    }

    @Override
    protected Collection<MessagingUser> getUsers() {
        return parent.getUsers();
    }

    @Override
    protected Boolean getIsBlocked() {
        return parent.getIsBlocked();
    }

    @Override
    protected Boolean getIsPublic() {
        return parent.getIsPublic();
    }
}
