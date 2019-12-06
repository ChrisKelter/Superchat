package selabws19.team2.graphqlskeleton.data.message;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.Channel;

/**
 * Listens for actions where channel gets updated
 * Publishes channel changes to the publisher which can be retrieved with {@link selabws19.team2.graphqlskeleton.data.channel.ChannelListener#getPublisher()}
 * ?? Everything static and not a singleton, because the postpersist ignores singleton annotation ??
 *
 * @see <a href="https://docs.jboss.org/hibernate/core/4.0/hem/en-US/html/listeners.html">official documentation</a>
 */

@Component
public class MessageListener {
    private static final PublishSubject<Message> subject = PublishSubject.create();
    private static final Observable<Message> publish = subject.publish().autoConnect();

    /**
     * @return a Publisher which will have all changed Channels
     */
    public static Flowable<Message> getPublisher() {
        return publish.toFlowable(BackpressureStrategy.BUFFER);
    }

    public static Observable<Message> getObservable() {
        return publish;
    }


    /**
     * Gets automatically called when a channel gets persisted, because of the {@link @EntityListener} annotation in the Channel
     *
     * @param c - The channel that was persisted
     */
    //@PostPersist
    //@PostUpdate
    public static void onMessageSend(Message m) {
        System.out.println(m + " in onchange with added messages");
        subject.onNext(m);
    }
}
