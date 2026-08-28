package hamza.maharmeh.model;

import hamza.maharmeh.dto.RegisterRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;

@Entity
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @Column(name = "user_email")
    private String email;
    private String username;
    private String hashedPassword;
    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialsNonExpired;
    private boolean isEnabled;

    Set<GrantedAuthority> authorities;


    public static User getUnAuthenticatedUser(String email,String username,String  hashedPassword) {
        User user = new User();
        user.email = email;
        user.username = username;
        user.hashedPassword = hashedPassword;
        user.isAccountNonExpired = true;
        user.isAccountNonLocked = true;
        user.isCredentialsNonExpired = true;
        user.isEnabled = false;
        return user;
    }
    @Override
    public Set<GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return hashedPassword;
    }
    @Override
    public String getUsername() {
        return email;
    }
    @Override
    public boolean isAccountNonExpired() {
        return isAccountNonExpired;
    }
    @Override
    public boolean isAccountNonLocked() {
        return isAccountNonLocked;
    }
    @Override
    public boolean isCredentialsNonExpired() {
        return isCredentialsNonExpired;
    }
    @Override
    public boolean isEnabled() {
        return isEnabled;
    }
}
