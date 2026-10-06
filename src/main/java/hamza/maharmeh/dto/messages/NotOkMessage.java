package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NotOkMessage(@JsonProperty("previous_message") Message previousMessage, String info) implements Message {

    public NotOkMessage(Message previousMessage) {
        this(previousMessage, null);
    }

    @Override
    public MessageType type() {
        return MessageType.NOT_OK;
    }
}
