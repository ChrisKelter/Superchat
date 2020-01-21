package selabws19.team2.graphqlskeleton.domain.user;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Representing the DTO of {@link User}
 * @author Christopher Kelter
 * @version 1.0
 */
@Getter
@Setter
@EqualsAndHashCode(of = "username")
public class UserDTO {
    public String username;
    public String password;
    public String firstName;
    public String lastName;
    public String avatar;
    public String email;
    public String phone;
    public String office;
    public DepartmentDTO department;
    public Set<UserRole> roles;
    boolean enabled;
    private EmailProperty emailProperty;
}
