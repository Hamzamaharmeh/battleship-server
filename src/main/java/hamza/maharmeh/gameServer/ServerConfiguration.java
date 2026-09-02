package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.meta.*;
import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;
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

    private final DisconnectManager disconnectManager;
    // event loops for the game ticks
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService eventLoops = Executors.newVirtualThreadPerTaskExecutor();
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
                if(gameManager.get(id).isGameOver()){
                    gameManager.remove(id);
                }
                player.getPlayerSession().receiveMessageFromGame(msg);
            };
             var game = new BattleshipGame(id,selfDeletingMailBox, new StandardMailBox(),disconnectManager);
             scheduler.schedule(() -> eventLoops.execute(game::gameTick),
                     1, TimeUnit.SECONDS);
             return game;
        });
        return gameManager;
    }

    @Bean
    public EventExecutorGroup eventExecutorGroup() {
        int threads = Runtime.getRuntime().availableProcessors();
        return new DefaultEventExecutorGroup(threads);
    }

}
