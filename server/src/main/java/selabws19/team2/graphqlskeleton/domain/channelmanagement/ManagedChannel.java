package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import java.util.Set;

public class ManagedChannel {
    String name;
    int id;
    ChannelUser creator;
    boolean isPublic;
    Set<ChannelUser> moderators;
    Set<ChannelUser> users;
    Set<ChannelUser> invited;
}
