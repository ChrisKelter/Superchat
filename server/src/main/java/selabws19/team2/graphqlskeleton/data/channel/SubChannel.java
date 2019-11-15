package selabws19.team2.graphqlskeleton.data.channel;

import net.bytebuddy.implementation.bind.annotation.Super;
import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import java.util.Set;

@Entity
public class SubChannel extends Channel {
    @ManyToOne
    SuperChannel superChannel;

    @Override
    Set<User> getUsers() {
        return superChannel.getUsers();
    }

    @Override
    Set<User> getModerators() {
        return superChannel.getModerators();
    }

    @Override
    public boolean isPublic() {
        return superChannel.isPublic();
    }
}
