package selabws19.team2.graphqlskeleton.domain.user;

import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.domain.user.data.model.DepartmentDomain;
import selabws19.team2.graphqlskeleton.domain.user.data.model.UserDomain;
import selabws19.team2.graphqlskeleton.domain.user.data.repository.DepartmentRepository;
import selabws19.team2.graphqlskeleton.domain.user.data.repository.UserRepository;
import selabws19.team2.graphqlskeleton.infrastructure.file.StorageService;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;

/**
 * UserService bridges between persistence and graphql
 * @author Christopher Kelter
 * @version 1.1
 */
@Service
public class UserService implements GraphQLQueryResolver, GraphQLMutationResolver {
    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final StorageService storageService;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public UserService(
            PasswordEncoder passwordEncoder,
            StorageService storageService,
            DepartmentRepository departmentRepository,
            UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.storageService = storageService;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    public UserDomain authUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? userRepository.load(auth.getName()) : null;
    }

    public UserDomain userByUsername(String username) {
        return userRepository.load(username);
    };

    public List<UserDomain> allUsers() {
        return userRepository.loadAll();
    };

    public UserDomain createUser(UserDomain user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        if (!userRepository.existsByUsername(user.getUsername())) {
            UserDomain createUser = new UserDomain();

            // save avatar if uploaded
            if(avatar != null) {
                try {
                    String fileName = storageService.store(avatar);
                    createUser.setAvatar(fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            //create department if no exists add assign to user
            if (!departmentRepository.exists(user.getDepartment())) {
                DepartmentDomain newDepartment = new DepartmentDomain();
                newDepartment.setName(user.getDepartment().getName());
                newDepartment = departmentRepository.save(newDepartment);
                createUser.setDepartment(newDepartment);
            } else {
                createUser.setDepartment(user.getDepartment());
            }
            createUser.setOffice(user.getOffice());
            createUser.setPhone(user.getPhone());
            createUser.setUsername(user.getUsername());
            createUser.setFirstName(user.getFirstName());
            createUser.setLastName(user.getLastName());
            createUser.setPassword(passwordEncoder.encode(user.getPassword()));
            createUser.setEnabled(user.isEnabled());

            if (authUser().getRoles().contains(UserRole.ADMIN)) {
                createUser.setRoles(user.getRoles());
            }

            // sets the roles for user and saves in database
            logger.info("new user created with username " + user.getUsername());
            return userRepository.save(createUser);
        } else {
            logger.info("user already existed");
            return null;    //username already exists
        }
    };

    public UserDomain updateUser(UserDomain user, Part tmp, DataFetchingEnvironment env) {
        Part avatar = env.getArgument("avatar");
        if (userRepository.existsByUsername(user.getUsername())) {
            UserDomain updateUser = userRepository.load(user.getUsername());
            DepartmentDomain oldDepartment = updateUser.getDepartment();

            // save avatar if uploaded
            if(avatar != null) {
                try {
                    String fileName = storageService.store(avatar);
                    updateUser.setAvatar(fileName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            //create department if no exists add assign to user
            if (!departmentRepository.exists(user.getDepartment())) {
                DepartmentDomain newDepartment = new DepartmentDomain();
                newDepartment.setName(user.getDepartment().getName());
                newDepartment = departmentRepository.save(newDepartment);
                updateUser.setDepartment(newDepartment);
            } else {
                updateUser.setDepartment(user.getDepartment());
            }

            updateUser.setOffice(user.getOffice());
            updateUser.setPhone(user.getPhone());
            updateUser.setFirstName(user.getFirstName());
            updateUser.setLastName(user.getLastName());
            updateUser.setEnabled(user.isEnabled());
            if (!(user.getPassword() == null || user.getPassword().equals("null") || user.getPassword().isEmpty())) {
                updateUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            if (authUser().getRoles().contains(UserRole.ADMIN)) {
                updateUser.setRoles(user.getRoles());
            }

            // if department has changed
            if(oldDepartment != null && !oldDepartment.equals(updateUser.getDepartment())) {
                // delete department if it is not assigned to other users
                departmentRepository.delete(oldDepartment);
            }
            return userRepository.save(updateUser);
        }

        else {
            return null;    //user does not exist
        }
    }

    public List<DepartmentDomain> allDepartments() {
        return this.departmentRepository.loadAll();
    }

    public boolean deleteUser(String username) {
        UserDomain user = userRepository.load(username);
        try {
            userRepository.delete(user);
            return true;
        } catch (AccessDeniedException e) {
            return false;   //tried do delete own user
        }
    };
}
