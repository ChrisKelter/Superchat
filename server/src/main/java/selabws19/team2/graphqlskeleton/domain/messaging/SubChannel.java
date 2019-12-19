package selabws19.team2.graphqlskeleton.domain.messaging;

import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

/**
 * Represents a SubChannel in the MessagingDomain
 *
 * @author Oskar Neuhuber
 */
@Entity
@SQLDelete(sql = "UPDATE SUB_CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
class SubChannel extends AbstractChannel {

    @ManyToOne
    private Channel channel;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SubChannel channel = (SubChannel) o;

        return id == channel.id;
    }
}
