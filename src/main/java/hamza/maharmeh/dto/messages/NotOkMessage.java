package hamza.maharmeh.dto.messages;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class NotOkMessage extends Message {

    @JsonProperty("previous_message")
    private final Message prevMessage;

    @JsonCreator
    public NotOkMessage(@JsonProperty("previous_message") Message prevMessage) {
        super(MessageType.NOT_OK);
        this.prevMessage = prevMessage;
    }

    @JsonCreator
    public NotOkMessage(@JsonProperty("previous_message") Message prevMessage, String info) {
        super(MessageType.NOT_OK, info);
        this.prevMessage = prevMessage;
    }
}
