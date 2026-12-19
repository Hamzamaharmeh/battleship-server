package hamza.maharmeh.gameServer.game.room.mailbox;

public interface PolledMailBox extends MailBox {
    DrainPipeline drain();
    void clear();
}
