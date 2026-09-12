package hamza.maharmeh.model;

import hamza.maharmeh.gameServer.game.GameType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Formula;

import java.util.EnumMap;

import java.util.Map;
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Table(name = "player_data")
public class PlayerData {

    @Id
    @Column(name="id")
    private String id;

    @ElementCollection
    @CollectionTable(name = "player_wins" , joinColumns = @JoinColumn(name = "player_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "game_type")
    @Column(name = "wins")
    private Map<GameType,Integer> gameWins = new EnumMap<>(GameType.class);

    @ElementCollection
    @CollectionTable(name = "player_losses" , joinColumns = @JoinColumn(name = "player_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "game_type")
    @Column(name = "losses")
    private Map<GameType,Integer> gameLosses = new EnumMap<>(GameType.class);

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    private String prevGameId;
    public void incrementWins(GameType gameType) {
        gameWins.put(gameType, gameWins.getOrDefault(gameType,0) + 1);
    }
    public void incrementLosses(GameType gameType) {
        gameLosses.put(gameType, gameLosses.getOrDefault(gameType,0) + 1);
    }

    public String getUsername() {
        return this.user == null ? null : user.getName();
    }

}
