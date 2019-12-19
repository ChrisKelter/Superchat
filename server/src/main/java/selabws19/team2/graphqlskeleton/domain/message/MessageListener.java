package selabws19.team2.graphqlskeleton.data.message;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Flowable;
import io.reactivex.Observable;
import io.reactivex.subjects.PublishSubject;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.channel.Channel;

/**
 * Message listener for message updates in a channel
 *
 *
 *
 * @see <a href="https://docs.jboss.org/hibernate/core/4.0/hem/en-US/html/listeners.html">official documentation</a>
 */

@Component
public class MessageListener {
    private static final PublishSubject<Message> subject = PublishSubject.create();
    private static final Observable<Message> publish = subject.publish().autoConnect();

    /**
     * @return a Publisher which will have all new Messages of the channel
     */
    public static Flowable<Message> getPublisher() {
        return publish.toFlowable(BackpressureStrategy.BUFFER);
    }

    public static Observable<Message> getObservable() {
        return publish;
    }


    public static void onMessageSend(Message m) {
        System.out.println(m + " in onchange with added messages");
        subject.onNext(m);
    }
}
