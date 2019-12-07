package selabws19.team2.graphqlskeleton.domain.authentication.data.repository;

import org.springframework.stereotype.Repository;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.PasswordResetDomain;
import selabws19.team2.graphqlskeleton.infrastructure.model.PasswordReset;
import selabws19.team2.graphqlskeleton.infrastructure.repository.PasswordResetJpaRepository;

import java.util.Date;

@Repository
public class PasswordResetRepository {
    private final PasswordResetJpaRepository passwordResetJpaRepository;
    private final ModelFactory modelFactory;

    public PasswordResetRepository(
            PasswordResetJpaRepository passwordResetJpaRepository,
            ModelFactory modelFactory) {
        this.passwordResetJpaRepository = passwordResetJpaRepository;
        this.modelFactory = modelFactory;
    }

    public PasswordResetDomain save(PasswordResetDomain passwordResetDomain) {
        PasswordReset inf = modelFactory.create(passwordResetDomain, PasswordReset.class);
        inf = passwordResetJpaRepository.save(inf);
        return modelFactory.create(inf, PasswordResetDomain.class);
    }

    public PasswordResetDomain load(AuthUser authUser) {
        PasswordReset passwordResetInf = passwordResetJpaRepository.findFirstByUser_Username(authUser.getUsername());
        return modelFactory.create(passwordResetInf, PasswordResetDomain.class);
    }

    public boolean expired(PasswordResetDomain passwordResetDomain) {
        String username = passwordResetDomain.getUser().getUsername();
        Date before = new Date();
        return passwordResetJpaRepository.existsByUser_UsernameAndExpireDateBefore(username, before);
    }

    public boolean exists(AuthUser authUser, Date before) {
        return passwordResetJpaRepository.existsByUser_UsernameAndExpireDateBefore(authUser.getUsername(), before);
    }
}
