package selabws19.team2.graphqlskeleton.domain.user.data.model;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import selabws19.team2.graphqlskeleton.infrastructure.model.Department;
import selabws19.team2.graphqlskeleton.infrastructure.model.RefreshToken;
import selabws19.team2.graphqlskeleton.infrastructure.model.UserRole;

import javax.persistence.*;
import java.util.Set;

public class UserDomain {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String avatar;
    private String email;
    private String phone;
    private String office;
    private DepartmentDomain department;
    private boolean enabled;
    private Set<UserRole> roles;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOffice() {
        return office;
    }

    public void setOffice(String office) {
        this.office = office;
    }

    public DepartmentDomain getDepartment() {
        return department;
    }

    public void setDepartment(DepartmentDomain department) {
        this.department = department;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<UserRole> getRoles() {
        return roles;
    }

    public void setRoles(Set<UserRole> roles) {
        this.roles = roles;
    }
}
