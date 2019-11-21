package selabws19.team2.graphqlskeleton.data.message;

import selabws19.team2.graphqlskeleton.data.user.User;
import javax.persistence.*;
import java.util.Date;

@Entity
public class Message {

    @Id
    @Column(length = 20)
    private int id;

    private String text;

    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    @ManyToOne
    private User creator;

    public Message(String text, Date timestamp, User creator) {
        this.text = text;
        this.timestamp = timestamp;
        this.creator = creator;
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

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }
}
