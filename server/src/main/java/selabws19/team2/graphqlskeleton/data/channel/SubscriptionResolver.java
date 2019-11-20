package selabws19.team2.graphqlskeleton.data.channel;

import com.coxautodev.graphql.tools.GraphQLSubscriptionResolver;
import org.reactivestreams.Publisher;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionResolver implements GraphQLSubscriptionResolver {

    private MessagePublisher messagePublisher;

    SubscriptionResolver(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    Publisher<MessageUpdate> notes() {
        return messagePublisher.getPublisher();
    }

}
