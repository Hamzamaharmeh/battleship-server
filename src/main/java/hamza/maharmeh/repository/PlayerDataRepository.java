package hamza.maharmeh.repository;

import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.model.PlayerData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerDataRepository extends JpaRepository<PlayerData,String > {
}
