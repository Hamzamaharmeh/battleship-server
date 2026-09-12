package hamza.maharmeh.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.Instant;

@Entity
@NoArgsConstructor
@Getter
@Table(name = "unverified_users")
public class UnverifiedUser {
    @Id
    private String email;
    private String username;
    private String hashedPassword;
    private Instant registrationTime;
    private String verificationCode;
    public UnverifiedUser(String email, String username, String hashedPassword, String code) {
        this.email = email;
        this.username = username;
        this.hashedPassword = hashedPassword;
        registrationTime = Instant.now();
        this.verificationCode = code;
    }
}
