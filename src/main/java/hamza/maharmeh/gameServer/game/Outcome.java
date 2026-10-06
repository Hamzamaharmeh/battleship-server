package hamza.maharmeh.gameServer.game;

import java.util.Objects;

public record Outcome(Result result, int placement) {

    public enum Result { WIN, LOSS, DRAW }

    public Outcome {
        Objects.requireNonNull(result, "result");
        if (placement < 1) {
            throw new IllegalArgumentException("Placement starts at 1: " + placement);
        }
        if (result == Result.WIN && placement != 1) {
            throw new IllegalArgumentException("A win must be placement 1, was " + placement);
        }
    }
}
