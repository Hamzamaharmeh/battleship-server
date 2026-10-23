package hamza.maharmeh.gameServer.game.meta;


import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.GameRoom;
import hamza.maharmeh.gameServer.game.PlayerInfo;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.game.meta.player.PlayerSession;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class MatchMakingManager {

    private final PolledMailBox mailBox;
    private final GameManager gameManager;
    private final Map<String,PlayerSession> playerInfoMap = new HashMap<>();
    private final MatchMaking matchMaking;

    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    public MatchMakingManager(PolledMailBox mailBox,GameManager gameManager, MatchMaking matchMaking) {
        this.mailBox = mailBox;
        this.matchMaking = matchMaking;
        this.gameManager = gameManager;
        scheduler.scheduleAtFixedRate(this::tick, 0, 1, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void stop() {
        scheduler.shutdown();
    }

    public void submit(PlayerSession session, ClientMessage msg) {
        mailBox.submit(session, msg);
    }
    public void createGame(String gameType, List<PlayerInfo> info) {
        GameRoom room = gameManager.create(gameType);
        for(PlayerInfo i : info){
            var sess = playerInfoMap.get(i.id());
            if(sess == null) continue;
            playerInfoMap.remove(i.id());
            sess.joinRoom(room);
        }
    }
    public boolean cancel(PlayerSession session) {
        return matchMaking.cancel(session.playerInfo());
    }
    private void tick() {
        mailBox.drain().consume((sess,msg) -> {
            switch (msg) {
                case JoinMatchmakingMessage join ->  {
                    if(playerInfoMap.containsKey(sess.id()) || sess.isInGame()) {
                        sess.receiveMessageFromGame(new NotOkMessage(msg));
                        break;
                    }
                    playerInfoMap.put(sess.id(),sess);
                    matchMaking.submit(sess.playerInfo(),join.gameType());
                    sess.receiveMessageFromGame(new OkMessage(msg));
                }
                case CancelMatchmakingMessage _ ->{
                    if(cancel(sess)) {
                        playerInfoMap.remove(sess.id());
                        sess.receiveMessageFromGame(new OkMessage(msg));
                    }else {
                        sess.receiveMessageFromGame(new NotOkMessage(msg));
                    }
                }
                case DisconnectedMessage _ -> cancel(sess);

                default -> throw new IllegalArgumentException();
            }
        });
    }
}
