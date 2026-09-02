package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class PlayMessage extends Message {
    public PlayMessage() {
        super(MessageType.PLAY);
    }

    public PlayMessage(String info) {
        super(MessageType.PLAY, info);
    }
}
