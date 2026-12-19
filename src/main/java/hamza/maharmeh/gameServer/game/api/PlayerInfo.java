package hamza.maharmeh.gameServer.game.api;

/**
 * What the server tells games about a player. Read-only.
 *
 * @param id   stable identifier of the player, chosen by the studio's Authenticator.
 *             Games use it as the key for their own stored data.
 * @param name display name that can be shown to other players
 */
public record PlayerInfo(String id, String name) {
}
