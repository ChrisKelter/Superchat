package selabws19.team2.graphqlskeleton.domain.messaging;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @JsonIgnore
    @ManyToOne
    private MessagingChannel channel;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<MessagingUser> informedUsers = new HashSet<>();

    private String attachment;

    public boolean isCreator(MessagingUser user){return creator.equals(user);}

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public MessagingUser getCreator() {
        return creator;
    }

    public void setCreator(MessagingUser creator) {
        this.creator = creator;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public MessagingChannel getChannel() {
        return channel;
    }

    public void setChannel(MessagingChannel channel) {
        this.channel = channel;
    }

    public Set<MessagingUser> getInformedUsers() {
        return informedUsers;
    }

    public void setInformedUsers(Set<MessagingUser> informedUsers) {
        this.informedUsers = informedUsers;
    }
}
