package hamza.maharmeh.gameServer;

import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.MailBox;
import hamza.maharmeh.gameServer.game.meta.MatchMaking;
import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;
import hamza.maharmeh.gameServer.util.DisconnectManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class ServerConfiguration {

    private final DisconnectManager disconnectManager;
    public  ServerConfiguration(DisconnectManager disconnectManager) {
        this.disconnectManager = disconnectManager;
    }
    @Bean
    public MatchMaking matchMaking(GameManager gameManager) {
        return new MatchMaking(gameManager);
    }


    @Bean
    public GameManager gameManager() {
        GameManager gameManager = new GameManager();

        gameManager.registerGame(GameType.BATTLESHIP, () -> {
            String id = UUID.randomUUID().toString();
            MailBox selfDeletingMailBox = (player, msg) -> {
                if(msg.type() == MessageType.WIN || msg.type() == MessageType.LOSE){
                    gameManager.remove(id);
                }
                player.getPlayerSession().receiveMessageFromGame(msg);
            };
            return new BattleshipGame(id,selfDeletingMailBox,disconnectManager);
        });
        return gameManager;
    }

}
