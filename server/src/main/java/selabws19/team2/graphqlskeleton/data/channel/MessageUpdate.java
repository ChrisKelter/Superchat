package selabws19.team2.graphqlskeleton.data.channel;

import java.util.Date;

public class MessageUpdate {

    private int id;
    private String text;
    private Date timestamp;
    private String creator;

    public MessageUpdate(int id, String text, Date timestamp, String creator) {
        this.id = id;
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

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }
}

