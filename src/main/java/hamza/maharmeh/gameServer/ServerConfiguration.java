package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.examples.battleship.BattleshipHooks;
import hamza.maharmeh.examples.battleship.BattleshipMatchMaking;
import hamza.maharmeh.gameServer.game.meta.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.StandardMailBox;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import hamza.maharmeh.gameServer.auth.Authenticator;
import hamza.maharmeh.gameServer.auth.DevAuthenticator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class ServerConfiguration {

    @Bean
    public MatchMaking matchMaking(@Lazy MatchMakingManager matchMakingManager) {
        return new BattleshipMatchMaking(matchMakingManager);
    }


    @Bean
    public GameManager gameManager() {
        GameManager gameManager = new GameManager();
        gameManager.registerGame("BATTLESHIP", () -> {
            return new GameRoom(BattleshipHooks::new, new StandardMailBox(), gameManager::remove, 50);
        });
        return gameManager;
    }

    /**
     * How players log in. A studio running this server replaces this with its own Authenticator.
     */
    @Bean
    public Authenticator authenticator() {
        return new DevAuthenticator();
    }

    @Bean
    public EventExecutorGroup eventExecutorGroup() {
        int threads = Runtime.getRuntime().availableProcessors();
        return new DefaultEventExecutorGroup(threads);
    }

}
