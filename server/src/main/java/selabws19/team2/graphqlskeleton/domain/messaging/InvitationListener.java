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
public class InvitationListener {

    private final PublishSubject<MessagingUser> subject = PublishSubject.create();

    private final Observable<MessagingUser> publish = subject.publish().autoConnect();

    public Flowable<MessagingUser> getInvitationUpdatesByUser(MessagingUser user) {
        return publish.toFlowable(BackpressureStrategy.BUFFER).filter(invitedUser->invitedUser.equals(user));
    }

    public void onInvitationUpdate(MessagingUser user){
        subject.onNext(user);
    }

}
