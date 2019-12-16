package selabws19.team2.graphqlskeleton.domain.messaging;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
class Channel extends AbstractChannel {

    private boolean isPublic;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<MessagingUser> moderators = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<MessagingUser> users = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    Set<MessagingUser> invited = new HashSet<>();

    @OneToMany(fetch = FetchType.EAGER)
    private Set<SubChannel> subChannels = new HashSet<>();


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Channel channel = (Channel) o;

        return id == channel.id;
    }
}
