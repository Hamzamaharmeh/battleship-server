package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.TurnBasedTwoPlayersGame;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotResult;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;


public class BattleshipGame extends TurnBasedTwoPlayersGame {


    private boolean settingUp;
    public BattleshipGame() {
        settingUp = true;
    }

    @Override
    protected void initialSetup(Player player1, Player player2) {

    }
    @Override
    protected BattleshipGameData createGameData(Player player,Player opponent) {
        return new BattleshipGameData(opponent,this,new BattleshipBoard());
    }

    @Override
    public void receiveMessageFromPlayer(Player player, Message msg) {
        switch (msg.type()) {
            case MessageType.BOARD_SETUP ->
                submitBoard(player, (BoardSetupMessage) msg);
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
            sendMessageToPlayer(player,MessageType.OK);
            if(opponentData.board().isReady()) this.settingUp = false;
        } catch (IllegalArgumentException e) {
            sendMessageToPlayer(player, new Message(MessageType.NOT_OK,e.getMessage()));
        }
    }
}
