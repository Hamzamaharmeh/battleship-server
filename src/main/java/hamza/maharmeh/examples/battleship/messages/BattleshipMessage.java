package hamza.maharmeh.examples.battleship.messages;

import hamza.maharmeh.dto.messages.GameMessage;

/**
 * Every message the Battleship protocol understands.
 */
public sealed interface BattleshipMessage extends GameMessage
        permits BoardSetupMessage, FireTorpedoMessage, BattleshipRematchMessage {
}
