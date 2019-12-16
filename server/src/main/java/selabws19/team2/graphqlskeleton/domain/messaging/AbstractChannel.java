package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.checkerframework.common.aliasing.qual.Unique;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;

/**
 * Entity that represents a Channel and SubChannel
 *
 * <a href ="https://thoughts-on-java.org/implement-soft-delete-hibernate">Soft deletion source</a>
 *
 * @author Oskar Neuhuber
 */
@MappedSuperclass
@Getter
@Setter
abstract class AbstractChannel {
    @GeneratedValue
    @Id
    protected int id;
    private boolean deleted;

    @Unique
    private String name;

    @ManyToOne
    private MessagingUser creator;
}
