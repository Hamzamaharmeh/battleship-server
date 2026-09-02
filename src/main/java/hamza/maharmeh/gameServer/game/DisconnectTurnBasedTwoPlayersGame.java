package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.util.DisconnectManager;
import static hamza.maharmeh.dto.messages.MessageType.*;
import java.util.HashSet;
import java.util.Set;

// long ass name
public abstract class DisconnectTurnBasedTwoPlayersGame extends TurnBasedTwoPlayersGame{

    private final DisconnectManager disconnectManager;
    private final Set<Player> disconnectedPlayers = new HashSet<>();
    private boolean disconnected;
    public DisconnectTurnBasedTwoPlayersGame(String id, MailBox outputBox, PolledMailBox inputBox, DisconnectManager disconnectManager) {
        super(id, outputBox, inputBox);
        this.disconnectManager = disconnectManager;
    }

    @Override
    public void gameTick() {
        if(disconnected){
            getInputMailBox()
                    .drain()
                    .drainIf((player, msg) ->
                            msg.type().equals(DISCONNECTED) ||
                            msg.type().equals(RE_CONNECTED))
                    .consume(this::messageHandler);
        }else {
            super.gameTick();
        }
    }
    @Override
    protected void messageHandler(Player player, Message msg) {

        switch(msg.type()) {
            case MessageType.DISCONNECTED -> {
                if(!disconnectedPlayers.contains(player)) {
                    disconnectedPlayers.add(player);
                    playerDisconnected(player);
                }
            }
            case MessageType.RE_CONNECTED -> {
                disconnectedPlayers.remove(player);
                playerReconnected(player, msg);
            }
            default -> super.messageHandler(player, msg);
        }
    }


    private void playerDisconnected(Player player) {
        if(disconnectManager.disconnectedCount(this) > 0) {
            // that means that two players disconnected
            return;
        }
        disconnected = true;
        sendMessageToPlayer(player.opponent(), new WaitMessage(30,"Opponent disconnected"));
        disconnectManager.disconnected(this,player, 30, () -> {
            getInputMailBox().clear();
            getInputMailBox().submit(player, new Message(MessageType.QUIT));
        });
    }

    private void playerReconnected(Player player, Message msg) {
        boolean success = disconnectManager.reconnected(this,player);
        if(success) {
            sendMessageToPlayer(player, new OkMessage(msg,"Reconnected successfully"));
            if(this.getPlayer1().equals(player)) {
                this.setPlayer1(player);
            }else {
                this.setPlayer2(player);
            }
        }else {
            sendMessageToPlayer(player, new NotOkMessage(msg, "Failed to reconnect"));
        }
    }
}
