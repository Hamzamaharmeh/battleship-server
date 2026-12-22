package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.auth.Authenticator;
import hamza.maharmeh.gameServer.game.room.GameRoom;
import hamza.maharmeh.gameServer.game.room.events.GameEvents;
import hamza.maharmeh.gameServer.game.session.GameManager;
import hamza.maharmeh.gameServer.game.matchmaking.MatchMakingManager;
import hamza.maharmeh.gameServer.game.room.mailbox.StandardMailBox;
import hamza.maharmeh.gameServer.handlers.OnlinePlayers;
import hamza.maharmeh.gameServer.handlers.inbound.AuthenticationHandler;
import hamza.maharmeh.gameServer.handlers.inbound.MessageToPlayerHandler;
import hamza.maharmeh.util.ReconnectTokens;
import hamza.maharmeh.util.ThreadPool;

import java.util.ArrayList;
import java.util.List;

public class ServerBuilder {

    private int port = 8080;
    private Authenticator authenticator;
    private boolean skipAuthenticationWithToken = false;
    private long reconnectTokenExpirationSeconds = 0;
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

    public ServerBuilder skipAuthenticationWithToken(long expirationSeconds) {
        if(expirationSeconds < 0) {
            throw new IllegalArgumentException("Token expiration can't be negative, got " + expirationSeconds);
        }
        this.skipAuthenticationWithToken = true;
        this.reconnectTokenExpirationSeconds = expirationSeconds;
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
        GameEvents.getInstance().addAttachListener(gameManager);
        GameEvents.getInstance().addDetachListener(gameManager);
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


        var reconnectTokens = new ReconnectTokens(reconnectTokenExpirationSeconds, threadPool::executeVirtualOnce);

        var authHandler = new AuthenticationHandler(
                authenticator,
                matchMakingManager,
                threadPool,
                gameManager,
                onlinePlayers,
                skipAuthenticationWithToken,
                reconnectTokens
        );


        var messageToPlayerHandler = new MessageToPlayerHandler(gameManager,onlinePlayers,reconnectTokens);

        return new Server(
                authHandler,
                messageToPlayerHandler,
                port,
                List.of(threadPool,matchMakingManager)
        );

    }

}
