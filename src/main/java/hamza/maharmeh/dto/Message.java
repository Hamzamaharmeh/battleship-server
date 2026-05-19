package hamza.maharmeh.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;

import java.util.HashMap;
import java.util.Map;
import static hamza.maharmeh.dto.MessageType.*;

public class Message {
    @JsonProperty
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
    private final MessageType type;

    @JsonCreator
    protected Message(@JsonProperty("type")  MessageType type) {
        this.type = type;
    }

    public MessageType type() {
        return type;
    }
    public String toString() {
        return "Message of type " +  type;
    }

}
