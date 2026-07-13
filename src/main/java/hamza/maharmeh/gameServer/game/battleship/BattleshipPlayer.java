package hamza.maharmeh.gameServer.game.battleship;

import hamza.maharmeh.dto.messages.Message;
import hamza.maharmeh.dto.messages.MessageType;
import hamza.maharmeh.gameServer.game.Player;
import hamza.maharmeh.gameServer.game.battleship.messages.BoardSetupMessage;
import hamza.maharmeh.gameServer.game.battleship.ships.BattleshipBoard;
import hamza.maharmeh.model.PlayerData;
import io.netty.channel.Channel;

import java.util.Objects;


public class BattleshipPlayer extends Player<BattleshipGameData,BattleshipPlayer> {

    public BattleshipPlayer(Channel channel, PlayerData playerData) {
        super(channel,playerData);
    }

    @Override
    public void  receiveMessageFromClient(Message msg) {
        if (Objects.requireNonNull(msg.type()) == MessageType.BOARD_SETUP) {
            ((BattleshipGame) (this.gameData.currentGame()))
                    .submitBoard(this, (BoardSetupMessage) msg);
        }
        super.receiveMessageFromClient(msg);
    }

    public BattleshipBoard board() {
        return this.gameData.board();
    }

    protected BattleshipPlayer self() {
        return this;
    }
}
