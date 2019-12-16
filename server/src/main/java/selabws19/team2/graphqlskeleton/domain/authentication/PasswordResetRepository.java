package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {
    PasswordReset findFirstByUser(AuthUser user);
    boolean existsByUserAndExpireDateBefore(AuthUser user, Date before);
}
