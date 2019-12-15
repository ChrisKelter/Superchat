package selabws19.team2.graphqlskeleton.domain2.authentication;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.domain2.authentication.PasswordReset;

import java.util.Date;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {
    PasswordReset findFirstByUser(AuthUser user);
    boolean existsByUserAndExpireDateBefore(AuthUser user, Date before);
}
