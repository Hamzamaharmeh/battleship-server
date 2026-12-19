package hamza.maharmeh.gameServer.game.js;

import com.google.protobuf.ByteString;
import hamza.maharmeh.gameServer.game.api.GameHooks;
import hamza.maharmeh.gameServer.game.api.PlayerInfo;
import hamza.maharmeh.gameServer.game.api.RoomHooks;
import hamza.maharmeh.gameServer.game.api.Seat;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Source;
import org.graalvm.polyglot.Value;

public class JsGameHooks implements GameHooks {

    private static final Engine engine = Engine.create("js");
    private static final HostAccess access = hostAccess();

    private final Context context;
    private final Value game;

    public JsGameHooks(RoomHooks room, Source source) {
        context = Context.newBuilder("js")
                .engine(engine)
                .allowHostAccess(access)
                .option("js.esm-eval-returns-exports", "true")
                .build();
        Value exports = context.eval(source);
        Value factory = exports.hasMember("default") ? exports.getMember("default") : null;
        if (factory == null || !factory.canExecute()) {
            context.close();
            throw new IllegalArgumentException(source.getName() + " must export a default function");
        }
        game = factory.execute(new JsRoom(room));
    }

    private static HostAccess hostAccess() {
        try {
            return HostAccess.newBuilder(HostAccess.EXPLICIT)
                    .allowAccess(Seat.class.getMethod("index"))
                    .allowAccess(PlayerInfo.class.getMethod("id"))
                    .allowAccess(PlayerInfo.class.getMethod("name"))
                    .build();
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    private Value call(String hook, Object... args) {
        return game.canInvokeMember(hook) ? game.invokeMember(hook, args) : null;
    }

    @Override
    public void onMessage(Seat sender, ByteString message) {
        throw new UnsupportedOperationException("JS games can't receive messages yet");
    }

    @Override
    public void onRoomCreation() {
        call("onRoomCreation");
    }

    @Override
    public void onRoomShutdown() {
        try {
            call("onRoomShutdown");
        } finally {
            context.close();
        }
    }

    @Override
    public void onGameTick() {
        call("onGameTick");
    }

    @Override
    public boolean canJoin(PlayerInfo player) {
        Value result = call("canJoin", player);
        return result == null || result.asBoolean();
    }

    @Override
    public void onJoin(Seat seat, PlayerInfo player) {
        call("onJoin", seat, player);
    }

    @Override
    public void onQuit(Seat player) {
        call("onQuit", player);
    }

    @Override
    public void onDisconnect(Seat player) {
        call("onDisconnect", player);
    }

    @Override
    public boolean canReconnect(Seat player) {
        Value result = call("canReconnect", player);
        return result == null || result.asBoolean();
    }

    @Override
    public void onReconnect(Seat player) {
        call("onReconnect", player);
    }
}
