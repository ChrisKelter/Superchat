package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.checkerframework.common.aliasing.qual.Unique;

import javax.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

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

    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean deleted;

    @Unique
    private String name;

    private MessagingUser creator;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "channel")
    private Set<Message> messages = new LinkedHashSet<>();

}
