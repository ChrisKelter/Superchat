package selabws19.team2.graphqlskeleton.domain.channelmanagement;


public class SubChannelDTO {
    private String name;
    private int id;
    private ChannelUser creator;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ChannelUser getCreator() {
        return creator;
    }

    public void setCreator(ChannelUser creator) {
        this.creator = creator;
    }
}
