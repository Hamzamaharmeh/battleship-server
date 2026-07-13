package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.dto.messages.PlayMessage;
import hamza.maharmeh.gameServer.game.GameData;
import hamza.maharmeh.gameServer.game.TurnBasedTwoPlayersGame;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotMessage;
import hamza.maharmeh.gameServer.game.battleship.messages.ShotResult;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;


public class BattleshipGame extends TurnBasedTwoPlayersGame<BattleshipGameData,BattleshipPlayer> {


    private boolean settingUp;
    private Message nextMessage;
    public BattleshipGame() {
        settingUp = false;
    }

    @Override
    protected void initialSetup(BattleshipPlayer player1, BattleshipPlayer player2) {

    }
    @Override
    protected BattleshipGameData createGameData(BattleshipPlayer player,BattleshipPlayer opponent) {
        return new BattleshipGameData(opponent,this,new BattleshipBoard());
    }

    @Override
    protected boolean isMoveLegal(BattleshipPlayer player, PlayMessage playMessage) {
        return !settingUp &&
                playMessage.row() >= 0 && playMessage.row() < 10 &&
                playMessage.col() >= 0 && playMessage.col() < 10 &&
                !player.opponent().board().isTileHit(playMessage.row(), playMessage.col());
    }

    @Override
    protected void changeGameState(BattleshipPlayer player, PlayMessage playMessage) {
        int row = playMessage.row();
        int col = playMessage.col();
        var opponent = player.opponent();
        boolean hit = opponent.board().hitTile(row,col);
        ShotResult result;
        if(hit && opponent.board().wasPrevSunk()) {
            result = ShotResult.SUNK;
        }else if(hit) {
            result = ShotResult.HIT;
        }else {
            result = ShotResult.MISS;
        }
        nextMessage = new ShotMessage(result,row,col);
    }
    @Override
    protected void sendMessagesAfterPlay(BattleshipPlayer player, BattleshipPlayer opponent) {
        sendMessageToPlayer(player,nextMessage);
        sendMessageToPlayer(opponent,nextMessage);
    }
    @Override
    protected boolean isWinning(BattleshipPlayer player,PlayMessage playMessage) {
        var opponent = player.opponent();
        return opponent.board().getShipCount() == 0;
    }

    // could multiple threads call this at the same time ?
    // because the if stattement could potentially get smoked by the two players
    // calling at the same time
    public void submitBoard(BattleshipPlayer player, BoardSetupMessage message) {
        try {
            BattleshipPlayer opponent = player.opponent();
            player.board().fill(message.getShipPlacements());
            sendMessageToPlayer(player,MessageType.OK);
            if(opponent.board().isReady()) this.settingUp = false;
        } catch (IllegalArgumentException e) {
            sendMessageToPlayer(player, new Message(MessageType.NOT_OK,e.getMessage()));
        }
    }
}
