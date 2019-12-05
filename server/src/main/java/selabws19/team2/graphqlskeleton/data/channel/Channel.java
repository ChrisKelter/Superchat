package selabws19.team2.graphqlskeleton.data.channel;

import org.hibernate.annotations.ResultCheckStyle;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import selabws19.team2.graphqlskeleton.data.message.Message;
import selabws19.team2.graphqlskeleton.data.user.User;

import javax.persistence.*;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;


@Entity
@EntityListeners(ChannelListener.class)
@SQLDelete(sql = "UPDATE CHANNEL SET deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
public class Channel extends AbstractChannel {

    // needed so the chennellistener gets called when an manytomany gets updated
    @Version
    private Long version;

    boolean isPublic;

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<User> moderators = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    private Set<User> users = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    Set<User> invited = new HashSet<>();

    @OneToMany(fetch = FetchType.EAGER)
    private Set<SubChannel> subChannels = new HashSet<>();

    @OneToMany(fetch = FetchType.EAGER)
    private Set<Message> messages;

    public int getId() {
        return id;
    }

        boolean getIsPublic () {
            return isPublic;
        }

        public void setIsPublic ( boolean aPublic){
            isPublic = aPublic;
        }

        Set<User> getUsers () {
            return users;
        }

        public Set<User> getModerators () {
            return moderators;
        }

        public Set<SubChannel> getSubChannels () {
            return subChannels;
        }


        public boolean addModerator (User moderator){
            boolean wasAdded = moderators.add(moderator);
            users.add(moderator);
            return wasAdded;
        }

        public boolean addUser (User user){
            return this.users.add(user);
        }

        public boolean removeUser (User user){
            return this.users.remove(user);
        }

        public Set<User> getInvited () {
            return invited;
        }

        public boolean invite (User user){
            return this.invited.add(user);
        }

        public boolean invite (Collection < User > usersToInvite) {
            usersToInvite = usersToInvite.stream().filter(user -> !this.users.contains(user)).collect(Collectors.toSet());
            return invited.addAll(usersToInvite);
        }

        public Set<Message> getMessages () {
            return messages;
        }

        public void setMessages (Set < Message > messages) {
            this.messages = messages;
        }

        public boolean unInvite (User user){
            return this.invited.remove(user);
        }


        @Override
        public boolean equals (Object o){
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            Channel channel = (Channel) o;

            return id == channel.id;
        }

        public boolean join (User user){
            if (isPublic || invited.contains(user)) {
                invited.remove(user);
                return users.add(user);
            }
            return false;
        }
}
