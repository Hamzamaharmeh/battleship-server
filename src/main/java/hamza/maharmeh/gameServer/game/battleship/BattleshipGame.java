package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.meta.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.game.TurnBasedTwoPlayersGame;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotResult;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;
import hamza.maharmeh.gameServer.util.DisconnectManager;


public class BattleshipGame extends TurnBasedTwoPlayersGame {


    private boolean settingUp;
    private final DisconnectManager disconnectManager;

    public BattleshipGame(String id, MailBox mailBox,DisconnectManager disconnectManager) {
        super(id,mailBox);
        settingUp = true;
        this.disconnectManager = disconnectManager;
    }

    @Override
    protected void initialSetup(Player player1, Player player2) {
        // The game doesn't need an initial setup
    }
    @Override
    protected BattleshipGameData createGameData(Player player,Player opponent) {
        return new BattleshipGameData(opponent,this,new BattleshipBoard());
    }

    @Override
    public void receiveFromPlayer(Player player, Message msg) {
        if(isGameOver()) {
            sendMessageToPlayer(player, new NotOkMessage(msg, "Game is over"));
            return;
        }
        switch (msg.type()) {
            case MessageType.BOARD_SETUP ->
                submitBoard(player, (BoardSetupMessage) msg);
            case MessageType.DISCONNECTED -> playerDisconnected(player);
            case MessageType.RE_CONNECTED -> playerReconnected(player,msg);
            default -> super.receiveFromPlayer(player, msg);
        }
    }
    @Override
    protected boolean isMoveLegal(Player player, PlayMessage playMessage) {
        var data = (BattleshipGameData ) player.getGameData();
        var opponentData = (BattleshipGameData) data.opponent().getGameData();
        return !settingUp &&
                playMessage.row() >= 0 && playMessage.row() < 10 &&
                playMessage.col() >= 0 && playMessage.col() < 10 &&
                !opponentData.board().isTileHit(playMessage.row(), playMessage.col());
    }

    @Override
    protected Message changeGameState(Player player, PlayMessage playMessage) {
        var data = (BattleshipGameData ) player.getGameData();
        var opponentData = (BattleshipGameData) data.opponent().getGameData();
        int row = playMessage.row();
        int col = playMessage.col();
        boolean hit = opponentData.board().hitTile(row,col);
        ShotResult result;
        if(hit && opponentData.board().wasPrevSunk()) {
            result = ShotResult.SUNK;
        }else if(hit) {
            result = ShotResult.HIT;
        }else {
            result = ShotResult.MISS;
        }
        return new ShotMessage(result,row,col);
    }
    @Override
    protected void sendMessagesAfterPlay(Player player, Player opponent,Message msg) {
        sendMessageToPlayer(player,msg);
        sendMessageToPlayer(opponent,msg);
    }
    @Override
    protected boolean isWinning(Player player,PlayMessage playMessage) {
        var data = (BattleshipGameData)  player.getGameData();
        var opponentData = (BattleshipGameData) data.opponent().getGameData();
        return opponentData.board().getShipCount() == 0;
    }

    // could multiple threads call this at the same time ?
    // because the if stattement could potentially get smoked by the two players
    // calling at the same time
    // I'm gonna say yes
    private synchronized void submitBoard(Player player, BoardSetupMessage message) {
        try {
            var data = (BattleshipGameData ) player.getGameData();
            var opponentData = (BattleshipGameData)data.opponent().getGameData();
            data.board().fill(message.getShipPlacements());
            sendMessageToPlayer(player, new OkMessage(message));

            if(opponentData.board().isReady()) this.settingUp = false;
        } catch (IllegalArgumentException e) {
            sendMessageToPlayer(player,new NotOkMessage(message,e.getMessage()));
        }
    }

    private void playerDisconnected(Player player) {
        if(disconnectManager.disconnectedCount(this) > 0) {
            // that means that two players disconnected
            return;
        }

        sendMessageToPlayer(player.opponent(), new WaitMessage(30,"Opponent disconnected"));
        disconnectManager.disconnected(this,player, 30, () -> {
            setGameOver(true);
            sendMessageToPlayer(player.opponent(), new Message(MessageType.WIN));
            // I don't know if I need this line but just in case
            sendMessageToPlayer(player, new Message(MessageType.LOSE));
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
