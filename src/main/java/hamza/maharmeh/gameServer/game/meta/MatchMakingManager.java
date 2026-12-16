package hamza.maharmeh.gameServer.game.meta;


import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import hamza.maharmeh.util.ThreadPool;
import jakarta.annotation.PreDestroy;
import lombok.Setter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MatchMakingManager {

    private final PolledMailBox mailBox;
    private final GameManager gameManager;
    private final Map<String,PlayerSession> playerInfoMap = new HashMap<>();
    private final Map<String,String> playerGames = new HashMap<>();
    @Setter
    private Map<String,MatchMaking> matchMakingMap = new HashMap<>();
    private final Logger logger = Logger.getAnonymousLogger();
    private final Future<?> cancelFuture;

    public MatchMakingManager(PolledMailBox mailBox, GameManager gameManager, ThreadPool threadPool) {
        this.mailBox = mailBox;
        this.gameManager = gameManager;
        cancelFuture = threadPool.execute(this::tick,  1000, 0);
    }

    @PreDestroy
    public void stop() {
        cancelFuture.cancel(true);
    }

    public void submit(PlayerSession session, ClientMessage msg) {
        mailBox.submit(session, msg);
    }
    public void createGame(String gameType, List<PlayerInfo> info) {
        GameRoom room = gameManager.create(gameType);
        for(PlayerInfo i : info){
            var sess = playerInfoMap.get(i.id());
            if(sess == null) continue;
            //playerInfoMap.remove(i.id());
            removePlayer(i.id());
            sess.joinRoom(room);
        }
    }

    private boolean cancel(PlayerSession session) {
        String game = playerGames.get(session.playerInfo().id());
        if(game == null) return false;
        boolean res =  matchMakingMap.get(game).cancel(session.playerInfo());
        if(!res) return false;
        removePlayer(session.id());
        return res;
    }
    private void tick() {
        try {
            mailBox.drain().consume((sess,msg) -> {
                switch (msg) {
                    case JoinMatchmakingMessage join ->  {
                        if(playerInfoMap.containsKey(sess.id()) || sess.isInGame() || !matchMakingMap.containsKey(join.gameType())) {
                            sess.receiveMessageFromGame(new NotOkMessage(msg));
                            break;
                        }
                        sess.receiveMessageFromGame(new OkMessage(msg));

                        addPlayer(sess.id(),sess, join.gameType());
                        matchMakingMap.get(join.gameType()).submit(sess.playerInfo());
                    }
                    case CancelMatchmakingMessage _ ->{
                        if(cancel(sess)) {
                            //playerInfoMap.remove(sess.id());
                            sess.receiveMessageFromGame(new OkMessage(msg));
                        }else {
                            sess.receiveMessageFromGame(new NotOkMessage(msg));
                        }
                    }
                    case DisconnectedMessage _ -> cancel(sess);

                    default -> throw new IllegalArgumentException();
                }
            });
        } catch (Exception e) {
            logger.log(Level.SEVERE, "An exception was thrown in matchmaking manager ", e);
        }
    }

    /**
     * This is the only place that adds to the player maps
     */
    private void addPlayer(String id,PlayerSession session, String game) {
        playerInfoMap.put(id,session);
        playerGames.put(id,game);
    }

    /**
     * This is the only place that removes from player maps
     */
    private void removePlayer(String id) {
        playerInfoMap.remove(id);
        playerGames.remove(id);
    }
}
