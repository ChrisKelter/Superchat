package selabws19.team2.graphqlskeleton.data.channel;

import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.Entity;
import javax.persistence.ManyToMany;
import java.util.List;
import java.util.Set;


@Entity
public class SuperChannel extends Channel {
    List<SubChannel> subChannels;
    boolean isPublic;

    @ManyToMany
    Set<User> moderators;

    @ManyToMany
    Set<User> users;


    @ManyToMany
    Set<User> invited;


    @Override
    boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    @Override
    Set<User> getUsers() {
        return users;
    }

    @Override
    public Set<User> getModerators() {
        return moderators;
    }

    public void setModerators(Set<User> moderators) {
        this.moderators = moderators;
    }

    public List<SubChannel> getSubChannels() {
        return subChannels;
    }

    public void setSubChannels(List<SubChannel> subChannels) {
        this.subChannels = subChannels;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public boolean addUser(User user){
        return this.users.add(user);
    }

    public boolean removeUser(User user){
        return this.users.remove(user);
    }

    public Set<User> getInvited() {
        return invited;
    }

    public void setInvited(Set<User> invited) {
        this.invited = invited;
    }

    public boolean invite(User user){
        return this.invited.add(user);
    }

    public boolean unInvite(User user){
        return this.invited.remove(user);
    }
}
