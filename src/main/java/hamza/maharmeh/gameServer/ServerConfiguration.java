package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.meta.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.StandardMailBox;
import hamza.maharmeh.util.ThreadPool;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import hamza.maharmeh.gameServer.auth.Authenticator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.Map;
import java.util.ServiceLoader;

@Configuration
public class ServerConfiguration {


    @Bean
    public GameManager gameManager(ThreadPool threadPool) {
        GameManager gameManager = new GameManager();
        ServiceLoader<GameDefinition> gameDefinitions = ServiceLoader.load(GameDefinition.class);

        for (GameDefinition def : gameDefinitions) {
            gameManager.registerGame(def.gameName(), () -> new GameRoom(def::createGameHooks, new StandardMailBox(), gameManager::remove, 50,threadPool));
        }

        return gameManager;
    }

    @Bean
    public Authenticator authenticator() {
        ServiceLoader<Authenticator> authenticator = ServiceLoader.load(Authenticator.class);
        if(authenticator.findFirst().isEmpty()) {
            throw new RuntimeException("No provided Authenticator implementation");
        }
        return authenticator.findFirst().get();
    }

    @Bean
    public EventExecutorGroup eventExecutorGroup() {
        int threads = Runtime.getRuntime().availableProcessors();
        return new DefaultEventExecutorGroup(threads);
    }

    @Bean
    public MatchMakingManager matchMakingManager(ThreadPool threadPool) {
        MatchMakingManager manager = new MatchMakingManager(new StandardMailBox(), gameManager(threadPool), threadPool);
        ServiceLoader<GameDefinition> gameDefinitions = ServiceLoader.load(GameDefinition.class);
        Map<String,MatchMaking> matchmakingMap = new HashMap<>();

        for (GameDefinition def : gameDefinitions) {
            matchmakingMap.put(def.gameName(), def.createMatchMaking(manager));
        }
        manager.setMatchMakingMap(matchmakingMap);
        return manager;
    }

}
