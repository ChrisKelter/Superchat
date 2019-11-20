package selabws19.team2.graphqlskeleton.data.channel;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.Flowable;
import io.reactivex.observables.ConnectableObservable;
import org.springframework.stereotype.Component;
import selabws19.team2.graphqlskeleton.data.message.Message;

@Component
public class MessagePublisher {

    private final Flowable<MessageUpdate> publisher;

    private ObservableEmitter<MessageUpdate> emitter;

    public MessagePublisher() {
        Observable<MessageUpdate> commentUpdateObservable = Observable.create(emitter -> {
            this.emitter = emitter;
        });

        ConnectableObservable<MessageUpdate> connectableObservable = commentUpdateObservable.share().publish();
        connectableObservable.connect();

        publisher = connectableObservable.toFlowable(BackpressureStrategy.BUFFER);
    }

    public void publish(final Message message) {
        emitter.onNext(new MessageUpdate(message.getId(), message.getText(), message.getTimestamp(), message.getCreator().getUsername()));
    }


    public Flowable<MessageUpdate> getPublisher() {
        return publisher;
    }

}
