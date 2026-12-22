package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.handlers.inbound.AuthenticationHandler;
import hamza.maharmeh.gameServer.handlers.inbound.MessageToPlayerHandler;
import hamza.maharmeh.messages.ReconnectToken;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.Getter;

import java.util.List;

public class Server implements  AutoCloseable{

    private final int port;
    private final WebSocketServerInitilizer webSocketServerInitilizer;
    private final List<AutoCloseable> resources;
    private EventLoopGroup group;
    private Channel serverChannel;
    @Getter
    private boolean isRunning = false;

    protected Server(AuthenticationHandler authenticationHandler,
                     MessageToPlayerHandler messageToPlayerHandler,
                     int port,
                     List<AutoCloseable> resources) {
        this.webSocketServerInitilizer = new WebSocketServerInitilizer(authenticationHandler,messageToPlayerHandler);
        this.port = port;
        this.resources = resources;
    }

    public void start() {
        group = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(group)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(webSocketServerInitilizer);
            ChannelFuture f = bootstrap.bind(port).sync();
            serverChannel = f.channel();
            isRunning = true;
            IO.println("Netty server started on port: " + port);
        }catch (InterruptedException e) {
           // I don't what to do with the exception here
            IO.println("Netty failed ");
        }
    }

    public void close() {
        if(serverChannel!=null){
            serverChannel.close();
        }
        if(group!=null){
            group.shutdownGracefully();
        }
        isRunning = false;
        for(AutoCloseable resource : resources) {
            try {
                resource.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        IO.println("Netty server stopped");
    }
}
