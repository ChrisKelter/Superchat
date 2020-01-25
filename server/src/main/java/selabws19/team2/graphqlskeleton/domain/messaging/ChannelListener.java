package selabws19.team2.graphqlskeleton.domain.messaging;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.stereotype.Component;

/**
 * Listener for invitations to a channel
 *
 * @author Oskar Neuhuber
 */
@Component
public class ChannelListener {

    private final PublishSubject<Channel> subject = PublishSubject.create();

    private final Observable<Channel> publish = subject.publish().autoConnect();

    public Flowable<Channel> getChannelUpdates() {
        return publish.toFlowable(BackpressureStrategy.BUFFER);
    }

    public void onChannelUpdate(Channel channel){
        subject.onNext(channel);
    }

}
