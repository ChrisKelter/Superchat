package selabws19.team2.graphqlskeleton.application.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import java.util.Set;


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
}
