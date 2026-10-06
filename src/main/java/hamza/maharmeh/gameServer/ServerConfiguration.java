package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameMove;
import hamza.maharmeh.gameServer.game.GamePhase;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;
import hamza.maharmeh.gameServer.game.battleship.BattleshipProtocol;
import hamza.maharmeh.gameServer.game.battleship.moves.BattleshipMove;
import hamza.maharmeh.gameServer.game.battleship.phases.BattleshipPhase;
import hamza.maharmeh.gameServer.game.meta.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.mailbox.MatchMaking;
import hamza.maharmeh.gameServer.game.meta.mailbox.StandardMailBox;
import hamza.maharmeh.gameServer.util.DisconnectManager;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Configuration
public class ServerConfiguration {

    @Bean
    public MatchMaking matchMaking(GameManager gameManager) {
        return new MatchMaking(gameManager);
    }


    @Bean
    public GameManager gameManager() {
        GameManager gameManager = new GameManager();
        gameManager.registerGame(GameType.BATTLESHIP, () -> {
            return new GameRoom<BattleshipPhase, BattleshipMove>(new BattleshipGame(),new BattleshipProtocol(),new StandardMailBox(),gameManager::remove);
        });
        return gameManager;
    }

    @Bean
    public EventExecutorGroup eventExecutorGroup() {
        int threads = Runtime.getRuntime().availableProcessors();
        return new DefaultEventExecutorGroup(threads);
    }

}
