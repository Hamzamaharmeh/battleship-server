package hamza.maharmeh.gameServer.game.matchmaking;


import hamza.maharmeh.messages.ClientEnvelope;
import hamza.maharmeh.gameServer.game.room.GameRoom;
import hamza.maharmeh.gameServer.game.api.PlayerInfo;
import hamza.maharmeh.gameServer.game.room.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.game.session.PlayerSession;
import hamza.maharmeh.gameServer.game.session.GameManager;
import hamza.maharmeh.util.ThreadPool;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MatchMakingManager implements AutoCloseable{

    private final PolledMailBox mailBox;
    private final GameManager gameManager;
    private final Map<String,PlayerSession> playerInfoMap = new HashMap<>();
    private final Map<String,String> playerGames = new HashMap<>();
    private final Map<String,MatchMaking> matchMakingMap = new ConcurrentHashMap<>();
    private final Logger logger = Logger.getAnonymousLogger();
    private final Future<?> cancelFuture;

    public MatchMakingManager(PolledMailBox mailBox, GameManager gameManager, ThreadPool threadPool) {
        this.mailBox = mailBox;
        this.gameManager = gameManager;
        cancelFuture = threadPool.execute(this::tick,  1000, 0);
    }

    public void register(String gameName, MatchMaking matchMaking) {
        matchMakingMap.put(gameName, matchMaking);
    }

    public void close() {
        cancelFuture.cancel(true);
    }

    public void submit(PlayerSession session, ClientEnvelope msg) {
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
                switch (msg.getPayloadCase()) {
                    case JOIN_MATCHMAKING ->  {
                        String gameType = msg.getJoinMatchmaking().getGameType();
                        if(playerInfoMap.containsKey(sess.id()) || sess.isInGame() || !matchMakingMap.containsKey(gameType)) {
                            sess.writeNotOkMessage(msg, "");
                            break;
                        }
                        sess.writeOkMessage(msg);

                        addPlayer(sess.id(),sess, gameType);
                        matchMakingMap.get(gameType).submit(sess.playerInfo());
                    }
                    case CANCEL_MATCHMAKING ->{
                        if(cancel(sess)) {
                            //playerInfoMap.remove(sess.id());
                            sess.writeOkMessage(msg);
                        }else {
                            sess.writeNotOkMessage(msg, "");
                        }
                    }
                    case DISCONNECTED -> cancel(sess);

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
