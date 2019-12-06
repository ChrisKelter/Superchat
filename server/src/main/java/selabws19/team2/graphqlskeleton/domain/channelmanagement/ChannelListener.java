package selabws19.team2.graphqlskeleton.domain.channelmanagement;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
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
public
class ChannelListener {

    private static final PublishSubject<ChannelDomain> subject = PublishSubject.create();
    private static final Observable<ChannelDomain> publish = subject.publish().autoConnect();


    /**
     * @return a Publisher which will have all changed Channels
     */
    public static Flowable<ChannelDomain> getPublisher() {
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
        ModelFactory channelFactory = new ModelFactory();
        System.out.println(changedChannel + " in onchange");
        subject.onNext(channelFactory.create(changedChannel, ChannelDomain.class));
    }
}
