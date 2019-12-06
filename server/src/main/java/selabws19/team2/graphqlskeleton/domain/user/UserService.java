package selabws19.team2.graphqlskeleton.domain.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import selabws19.team2.graphqlskeleton.application.model.DepartmentDTO;
import selabws19.team2.graphqlskeleton.application.model.UserDTO;
import selabws19.team2.graphqlskeleton.domain.ModelFactory;
import selabws19.team2.graphqlskeleton.domain.authentication.AuthenticationService;
import selabws19.team2.graphqlskeleton.domain.authentication.data.model.AuthUser;
import selabws19.team2.graphqlskeleton.domain.storage.StorageService;
import selabws19.team2.graphqlskeleton.domain.user.data.model.DepartmentDomain;
import selabws19.team2.graphqlskeleton.domain.user.data.model.UserDomain;
import selabws19.team2.graphqlskeleton.domain.user.data.repository.DepartmentRepository;
import selabws19.team2.graphqlskeleton.domain.user.data.repository.UserRepository;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;

/**
 * UserService bridges between usermanagement domain and application layer
 * @author Christopher Kelter
 * @version 1.1
 */
@Service
public class UserService {
    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final StorageService storageService;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ModelFactory modelFactory;
    private final AuthenticationService authenticationService;

    public UserService(
            PasswordEncoder passwordEncoder,
            StorageService storageService,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            ModelFactory modelFactory,
            AuthenticationService authenticationService) {
        this.passwordEncoder = passwordEncoder;
        this.storageService = storageService;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.modelFactory = modelFactory;
        this.authenticationService = authenticationService;
    }

    public UserDTO userByUsername(String username) {
        UserDomain user = userRepository.load(username);
        return modelFactory.create(user, UserDTO.class);
    }

    public UserDTO loadAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDomain user = auth != null ? userRepository.load(auth.getName()) : null;
        return modelFactory.create(user, UserDTO.class);
    }

    public List<UserDTO> allUsers() {
        List<UserDomain> userDomains = userRepository.loadAll();
        return modelFactory.createList(userDomains, UserDTO.class);
    }

    public UserDTO createUser(UserDTO userDTO, Part avatar) {
        UserDomain currentUser = modelFactory.create(authenticationService.loadAuthenticated(), UserDomain.class);
        UserDomain user = modelFactory.create(userDTO, UserDomain.class);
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

            if (currentUser.getRoles().contains(UserRole.ADMIN)) {
                createUser.setRoles(user.getRoles());
            }

            // saves in database
            logger.info("new user created with username " + user.getUsername());
            UserDomain savedUser =  userRepository.save(createUser);
            return modelFactory.create(savedUser, UserDTO.class);
        } else {
            logger.info("user already existed");
            return null;    //username already exists
        }
    };

    public UserDTO updateUser(UserDTO userDTO, Part avatar) {
        UserDomain currentUser = modelFactory.create(authenticationService.loadAuthenticated(), UserDomain.class);
        UserDomain user = modelFactory.create(userDTO, UserDomain.class);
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

            if (currentUser.getRoles().contains(UserRole.ADMIN)) {
                updateUser.setRoles(user.getRoles());
            }

            // if department has changed
            if(oldDepartment != null && !oldDepartment.equals(updateUser.getDepartment())) {
                // delete department if it is not assigned to other users
                departmentRepository.delete(oldDepartment);
            }
            UserDomain savedUser = userRepository.save(updateUser);
            return modelFactory.create(savedUser, UserDTO.class);
        }

        else {
            return null;    //user does not exist
        }
    }

    public List<DepartmentDTO> allDepartments() {
        List<DepartmentDomain> departmentDomains = this.departmentRepository.loadAll();
        return modelFactory.createList(departmentDomains, DepartmentDTO.class);
    }

    public boolean deleteUser(String username) {
        UserDomain user = userRepository.load(username);
        try {
            userRepository.delete(user);
            return true;
        } catch (AccessDeniedException e) {
            return false;   //tried do delete own user
        }
    }
}
