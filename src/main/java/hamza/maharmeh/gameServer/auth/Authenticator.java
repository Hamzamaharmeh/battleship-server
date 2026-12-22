package hamza.maharmeh.gameServer.auth;

import hamza.maharmeh.gameServer.game.api.PlayerInfo;
import io.netty.handler.codec.http.FullHttpRequest;

import java.util.Optional;

/**
 * Decides who is on a new connection, using the WebSocket handshake request
 * (headers, cookies, query parameters, ...). The studio running the server
 * provides one implementation for all of its games.
 *
 * The server calls this off the network threads, so implementations may block
 * (database lookups, calls to another service).
 */
public interface Authenticator {

    /**
     * @return the player on this connection, or empty to reject the connection
     */
    Optional<PlayerInfo> authenticate(FullHttpRequest handshake);
}
