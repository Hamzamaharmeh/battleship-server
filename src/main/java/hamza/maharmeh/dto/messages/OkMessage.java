package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OkMessage extends Message {

    @JsonProperty("previous_message")
    private final Message prevMessage;

    @JsonCreator
    public OkMessage(@JsonProperty("previous_message") Message prevMessage) {
        super(MessageType.OK);
        this.prevMessage = prevMessage;
    }

    @JsonCreator
    public OkMessage(@JsonProperty("previous_message") Message prevMessage, String info) {
        super(MessageType.OK, info);
        this.prevMessage = prevMessage;
    }
}
