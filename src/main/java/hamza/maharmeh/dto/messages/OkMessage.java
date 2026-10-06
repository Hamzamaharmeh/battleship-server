package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OkMessage(@JsonProperty("previous_message") Message previousMessage, String info) implements Message {

    public OkMessage(Message previousMessage) {
        this(previousMessage, null);
    }

    @Override
    public MessageType type() {
        return MessageType.OK;
    }
}
