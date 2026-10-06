package hamza.maharmeh.gameServer.game;

import hamza.maharmeh.dto.messages.GameMessage;
import hamza.maharmeh.dto.messages.Message;

import java.util.List;

public interface GameProtocol <P extends GamePhase, M extends GameMove>{
    M toMove(GameMessage message);
    Message toMessage(P phase, List<GameEvent> events, Seat seat);
}
