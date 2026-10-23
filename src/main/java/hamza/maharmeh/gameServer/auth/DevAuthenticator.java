package hamza.maharmeh.gameServer.auth;

import hamza.maharmeh.gameServer.game.PlayerInfo;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;

import java.util.List;
import java.util.Optional;

/**
 * Testing only: ws://host:port/websocket?player=alice logs in as "alice", no password.
 * Anyone can play as any name, so this must never run outside local testing.
 */
public class DevAuthenticator implements Authenticator {

    @Override
    public Optional<PlayerInfo> authenticate(FullHttpRequest handshake) {
        String name = new QueryStringDecoder(handshake.uri()).parameters()
                .getOrDefault("player", List.of()).stream().findFirst().orElse("");
        return name.isBlank() ? Optional.empty() : Optional.of(new PlayerInfo(name, name));
    }
}
