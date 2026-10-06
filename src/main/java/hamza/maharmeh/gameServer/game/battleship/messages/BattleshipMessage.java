package hamza.maharmeh.gameServer.game.battleship.messages;

import hamza.maharmeh.dto.messages.GameMessage;

/**
 * Every message the Battleship protocol understands.
 */
public sealed interface BattleshipMessage extends GameMessage
        permits BoardSetupMessage, FireTorpedoMessage, BattleshipRematchMessage {
}
