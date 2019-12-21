package selabws19.team2.graphqlskeleton.domain.authentication;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;

interface PasswordResetRepository extends JpaRepository<PasswordReset, String> {
    PasswordReset findFirstByToken(String token);
}
