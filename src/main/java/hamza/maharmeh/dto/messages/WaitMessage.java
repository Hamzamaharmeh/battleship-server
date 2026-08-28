package hamza.maharmeh.dto.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WaitMessage extends Message{
    private final int amountInSeconds;
    @JsonCreator
    public WaitMessage(@JsonProperty("wait_time") int amountInSeconds) {
        super(MessageType.WAIT);
        this.amountInSeconds = amountInSeconds;
    }

    @JsonCreator
    public WaitMessage(@JsonProperty("wait_time") int amountInSeconds, String info) {
        super(MessageType.WAIT,info);
        this.amountInSeconds = amountInSeconds;
    }
    @JsonProperty("wait_time")
    public int amountInSeconds() {
        return amountInSeconds;
    }
}
