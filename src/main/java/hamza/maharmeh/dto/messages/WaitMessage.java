package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WaitMessage(@JsonProperty("wait_time") int amountInSeconds, String info) implements Message {

    public WaitMessage(int amountInSeconds) {
        this(amountInSeconds, null);
    }

    @Override
    public MessageType type() {
        return MessageType.WAIT;
    }
}
