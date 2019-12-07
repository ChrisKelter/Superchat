package selabws19.team2.graphqlskeleton.infrastructure.model;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import selabws19.team2.graphqlskeleton.domain.channelmanagement.ChannelListener;
import selabws19.team2.graphqlskeleton.domain2.user.User;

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
public class Channel extends AbstractChannel {

    private boolean isPublic;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<User> moderators = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<User> users = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    Set<User> invited = new HashSet<>();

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
