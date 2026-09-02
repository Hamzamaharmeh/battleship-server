package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.*;
import hamza.maharmeh.gameServer.game.DisconnectTurnBasedTwoPlayersGame;
import hamza.maharmeh.gameServer.game.battleship.messages.BattleshipPlayMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotMessage;
import hamza.maharmeh.gameServer.game.meta.mailbox.MailBox;
import hamza.maharmeh.gameServer.game.meta.player.Player;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotResult;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;
import hamza.maharmeh.gameServer.game.meta.mailbox.PolledMailBox;
import hamza.maharmeh.gameServer.util.DisconnectManager;


public class BattleshipGame extends DisconnectTurnBasedTwoPlayersGame {


    private boolean settingUp;

    public BattleshipGame(String id, MailBox outputMailBox, PolledMailBox inputMailBox, DisconnectManager disconnectManager) {
        super(id,outputMailBox,inputMailBox,disconnectManager);
        settingUp = true;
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
    public void messageHandler(Player player, Message msg) {
        switch (msg.type()) {
            case MessageType.BOARD_SETUP ->
                submitBoard(player, (BoardSetupMessage) msg);
            default -> super.messageHandler(player, msg);
        }
    }
    @Override
    protected boolean isMoveLegal(Player player, PlayMessage playMessage) {
        var data = (BattleshipGameData ) player.getGameData();
        var opponentData = (BattleshipGameData) data.opponent().getGameData();
        var battleMessage = (BattleshipPlayMessage) playMessage;
        return !settingUp &&
                battleMessage.row() >= 0 && battleMessage.row() < 10 &&
                battleMessage.col() >= 0 && battleMessage.col() < 10 &&
                !opponentData.board().isTileHit(battleMessage.row(), battleMessage.col());
    }

    @Override
    protected Message changeGameState(Player player, PlayMessage playMessage) {
        var data = (BattleshipGameData ) player.getGameData();
        var opponentData = (BattleshipGameData) data.opponent().getGameData();
        var battleMessage = (BattleshipPlayMessage) playMessage;
        int row = battleMessage.row();
        int col = battleMessage.col();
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
}
