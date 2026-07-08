package hamza.maharmeh.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Table(name = "player_data")
public class PlayerData {

    @Id
    private String email;
    @Formula(value = "SELECT u.username from users where u.id = user_id")
    private String username;
    private int wins;
    private int losses;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    public void incrementWins() {
        wins++;
    }
    public void incrementLosses() {
        losses++;
    }
}
