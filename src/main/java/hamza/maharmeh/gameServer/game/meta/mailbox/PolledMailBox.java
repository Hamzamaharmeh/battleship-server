package hamza.maharmeh.gameServer.game.meta.mailbox;

public interface PolledMailBox extends MailBox {
    DrainPipeline drain();
    void clear();
}
