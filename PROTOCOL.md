# Protocol

Messages: `src/main/proto/server_messages.proto`

## Connection

- WebSocket at `/websocket`, binary frames, one protobuf envelope per frame.
- Auth happens on the handshake request via the pluggable `Authenticator`.
  Rejected, or player already connected → `401` and close.
- The server closes a connection after 15s with no incoming message. Clients send
  `heart_beat` (server echoes it).

## Client → Server (`ClientEnvelope`)

| # | Field | Reply |
|---|---|---|
| 1 | `join_matchmaking { game_type }` | `Ok` / `NotOk` |
| 2 | `cancel_matchmaking` | `Ok` / `NotOk` |
| 3 | `quit` | none, `NotOk` if not in a game |
| 4 | `heart_beat` | `heart_beat` |
| 5 | `game { payload }` | whatever the game sends, `NotOk` if not in a game |

Fields 20–22 are server-internal. Clients get a `NotOk` if they send them.

## Server → Client (`ServerEnvelope`)

| # | Field | Meaning |
|---|---|---|
| 1 | `ok { previous_type, info }` | request succeeded |
| 2 | `not_ok { previous_type, info }` | request failed |
| 3 | `heart_beat` | heartbeat reply |
| 4 | `game { payload }` | message from the game |
| 5 | `reconnect_token { token }` | token for reconnecting |

`previous_type` = the `ClientEnvelope` field number being answered (0 = pipeline error).

## Game messages

`GameMessage.payload` is opaque to the server. Each game defines its own format.
A new game needs no protocol changes.

## Flow

1. Connect and authenticate.
2. `join_matchmaking` → `ok`.
3. Match found → the game sends its first `game` message (no `ok`).
4. Exchange `game` messages.
5. `quit`, or the game closes the room.

On disconnect, the player is removed from matchmaking and the game's `onDisconnect` runs.

## Reconnect

TODO: token-based, in progress.
