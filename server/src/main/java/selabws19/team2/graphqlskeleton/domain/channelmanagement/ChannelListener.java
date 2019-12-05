package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.infrastructure.model.Channel;

import javax.persistence.PostPersist;
import javax.persistence.PostUpdate;

/**
 * Listens for actions where channel gets updated
 * Publishes channel changes to the publisher which can be retrieved with {@link ChannelListener#getPublisher()}
 * ?? Everything static and not a singleton, because the postpersist ignores singleton annotation ??
 *
 * @see <a href="https://docs.jboss.org/hibernate/core/4.0/hem/en-US/html/listeners.html">official documentation</a>
 */

@Component
public class ChannelListener {

    private static final PublishSubject<ManagedChannel> subject = PublishSubject.create();
    private static final Observable<ManagedChannel> publish = subject.publish().autoConnect();


    /**
     * @return a Publisher which will have all changed Channels
     */
    public static Flowable<ManagedChannel> getPublisher() {
        return publish.toFlowable(BackpressureStrategy.BUFFER);
    }


    /**
     * Gets automatically called when a channel gets persisted, because of the {@link @EntityListener} annotation in the Channel
     *
     * @param changedChannel - The channel that was persisted
     */
    @PostPersist
    @PostUpdate
    public static void onChannelChange(Channel changedChannel) {
        ChannelFactory channelFactory = new ChannelFactory();
        System.out.println(changedChannel + " in onchange");
        subject.onNext(channelFactory.createManagedChannel(changedChannel));
    }
}
