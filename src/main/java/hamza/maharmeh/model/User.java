package hamza.maharmeh.model;

import hamza.maharmeh.dto.RegisterRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name= "id")
    @Getter
    private String id;
    @Column(unique = true)
    private String email;
    private String username;
    private String hashedPassword;
    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialsNonExpired;
    private boolean isEnabled;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="id")
    private PlayerData playerData;

    Set<GrantedAuthority> authorities;


    public static User getLoggedInUser(String email,String username, String hashedPassword) {
        User user = new User();
        user.email = email;
        user.username = username;
        user.hashedPassword = hashedPassword;
        user.isAccountNonExpired = true;
        user.isAccountNonLocked = true;
        user.isCredentialsNonExpired = true;
        user.isEnabled = true;
        return user;
    }
    public void enable() {
        this.isEnabled = true;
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
    public String getName() {
        return username;
    }
    public String getEmail() {
        return email;
    }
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

    @Override
    public boolean equals(Object o) {
        if(o == null) return false;
        if(o == this) return true;
        if(!(o instanceof User u)) return false;
        return u.id.equals(this.id);
    }
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
