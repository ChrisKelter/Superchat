package selabws19.team2.graphqlskeleton.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.PasswordReset;
import selabws19.team2.graphqlskeleton.infrastructure.model.User;

import java.util.Date;

public interface PasswordResetJpaRepository extends JpaRepository<PasswordReset, Long> {
    PasswordReset findFirstByUser_Username(String username);
    boolean existsByUser_UsernameAndExpireDateBefore(String username, Date before);
}
