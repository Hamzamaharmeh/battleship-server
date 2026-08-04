package hamza.maharmeh.gameServer;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class Server implements SmartLifecycle {

    private final int port;
    private final WebSocketServerInitilizer webSocketServerInitilizer;
    private EventLoopGroup group;
    private Channel serverChannel;
    private boolean isRunning = false;

    public Server(WebSocketServerInitilizer webSocketServerInitilizer,
                  @Value("${netty.server.port:8081}") int port) {
        this.webSocketServerInitilizer = webSocketServerInitilizer;
        this.port = port;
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
    @Override
    public void stop() {
        if(serverChannel!=null){
            serverChannel.close();
        }
        if(group!=null){
            group.shutdownGracefully();
        }
        isRunning = false;
        IO.println("Netty server stopped");
    }
    public boolean isRunning() {
        return isRunning;
    }
}
