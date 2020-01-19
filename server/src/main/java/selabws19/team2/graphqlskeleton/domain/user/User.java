package selabws19.team2.graphqlskeleton.domain.user;

import org.hibernate.annotations.*;

import javax.persistence.Entity;
import javax.persistence.*;
import java.util.Date;
import java.util.Set;

/**
 * Entity representing users.
 * @author Christopher Kelter
 * @version 1.3
 */
@Entity
@SQLDelete(sql = "UPDATE USER SET deleted = true WHERE username = ?", check = ResultCheckStyle.COUNT)
@Where(clause = "deleted = false")
public class User {
    @Id
    @Column(length = 20)
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String avatar;
    private String email;
    private String phone;
    private String office;
    @ManyToOne
    private Department department;
    @Column(columnDefinition = "boolean default true", nullable = false)
    private boolean enabled;

    @Fetch(FetchMode.SELECT)
    @ElementCollection(targetClass = UserRole.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "User_UserRole")
    @Enumerated(EnumType.STRING)
    private Set<UserRole> roles;

    @Enumerated(EnumType.STRING)
    private EmailProperty emailProperty;

    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean deleted;
    @Temporal(TemporalType.TIMESTAMP)
    private Date createDate;
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateDate;


    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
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

    public Set<UserRole> getRoles() {
        return roles;
    }

    public void setRoles(Set<UserRole> roles) {
        this.roles = roles;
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

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;
        return username.equals(user.username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Date updateDate) {
        this.updateDate = updateDate;
    }

    public EmailProperty getEmailProperty() {
        return emailProperty;
    }

    public void setEmailProperty(EmailProperty emailProperty) {
        this.emailProperty = emailProperty;
    }
}
