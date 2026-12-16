package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.auth.Authenticator;
import hamza.maharmeh.gameServer.game.meta.GameManager;
import hamza.maharmeh.gameServer.game.meta.MatchMakingManager;
import hamza.maharmeh.gameServer.game.meta.mailbox.StandardMailBox;
import hamza.maharmeh.gameServer.handlers.OnlinePlayers;
import hamza.maharmeh.gameServer.handlers.inbound.AuthenticationHandler;
import hamza.maharmeh.gameServer.handlers.inbound.MessageToPlayerHandler;
import hamza.maharmeh.util.ThreadPool;

import java.util.ArrayList;
import java.util.List;

public class ServerBuilder {

    private int port;
    private Authenticator authenticator;
    private final List<GameDefinition> games = new ArrayList<>();

    ServerBuilder port(int port) {
        this.port = port;
        return this;
    }

    ServerBuilder authenticator(Authenticator authenticator) {
        this.authenticator = authenticator;
        return this;
    }

    ServerBuilder addGame(GameDefinition gameDefinition) {
        games.add(gameDefinition);
        return this;
    }

    Server build() {

        var polledMailBox = new StandardMailBox();
        var threadPool = new ThreadPool();
        var gameManager = new GameManager();
        var onlinePlayers = new OnlinePlayers();
        var matchMakingManager = new MatchMakingManager(
                polledMailBox,
                gameManager,
                threadPool
        );

        var authHandler = new AuthenticationHandler(
                authenticator,
                matchMakingManager,
                threadPool,
                gameManager,
                onlinePlayers
        );

        var messageToPlayerHandler = new MessageToPlayerHandler(gameManager,onlinePlayers);

        return new Server(
                authHandler,
                messageToPlayerHandler,
                port,
               List.of(threadPool,matchMakingManager)
        );

    }

}
