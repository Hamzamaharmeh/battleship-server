package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.auth.Authenticator;
import hamza.maharmeh.gameServer.game.GameRoom;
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

    private ServerBuilder(){}

    public static ServerBuilder builder() {
        return  new ServerBuilder();
    }

    public ServerBuilder port(int port) {
        this.port = port;
        return this;
    }

    public ServerBuilder authenticator(Authenticator authenticator) {
        this.authenticator = authenticator;
        return this;
    }

    public ServerBuilder addGame(GameDefinition gameDefinition) {
        games.add(gameDefinition);
        return this;
    }

    public Server build() {

        var polledMailBox = new StandardMailBox();
        var threadPool = new ThreadPool();
        var gameManager = new GameManager();
        for(GameDefinition gameDefinition : games) {
            gameManager.registerGame(gameDefinition.gameName(), () -> new GameRoom(
                    gameDefinition::createGameHooks,
                    new StandardMailBox(),
                    gameManager::remove,
                    50,
                    threadPool
            ));
        }


        var onlinePlayers = new OnlinePlayers();
        var matchMakingManager = new MatchMakingManager(
                polledMailBox,
                gameManager,
                threadPool
        );

        for(GameDefinition gameDefinition : games) {
            matchMakingManager.register(gameDefinition.gameName(), gameDefinition.createMatchMaking(matchMakingManager));
        }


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
