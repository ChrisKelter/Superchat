package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a Message in the MessagingDomain
 *
 * @author Oskar Neuhuber
 */
@Getter
@Setter
@Entity
@SQLDelete(sql = "UPDATE MESSAGE SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
class Message {
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean deleted;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    private String text;

    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    private MessagingUser creator;

    @ManyToMany(fetch = FetchType.EAGER)
    Set<Tag> tags = new HashSet<>();

    public boolean isCreator(MessagingUser user){return creator.equals(user);}


}
