package selabws19.team2.graphqlskeleton.data.channel;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.stereotype.Component;

/**
 * Listens for actions where channel gets updated
 * Publishes channel changes to the publisher which can be retrieved with {@link ChannelListener#getPublisher()}
 * ?? Everything static and not a singleton, because the postpersist ignores singleton annotation ??
 *
 * @see <a href="https://docs.jboss.org/hibernate/core/4.0/hem/en-US/html/listeners.html">official documentation</a>
 */

@Component
public class ChannelListener {
    private static final PublishSubject<Channel> subject = PublishSubject.create();
    private static final Observable<Channel> publish = subject.publish().autoConnect();

    /**
     * @return a Publisher which will have all changed Channels
     */
    public static Flowable<Channel> getPublisher() {
        return publish.toFlowable(BackpressureStrategy.BUFFER);
    }

    public static Observable<Channel> getObservable() {
        return publish;
    }


    /**
     * Gets automatically called when a channel gets persisted, because of the {@link @EntityListener} annotation in the Channel
     *
     * @param c - The channel that was persisted
     */
    //@PostPersist
    //@PostUpdate
    public static void onChannelChange(Channel c) {
        System.out.println(c + " in onchange");
        subject.onNext(c);
    }
}
