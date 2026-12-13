package hamza.maharmeh.gameServer;

import hamza.maharmeh.util.ThreadPool;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
@Component
public class Server implements SmartLifecycle {

    private final ThreadPool threadPool;
    private final int port;
    private final WebSocketServerInitilizer webSocketServerInitilizer;
    private EventLoopGroup group;
    private Channel serverChannel;
    @Getter
    private boolean isRunning = false;

    public Server(WebSocketServerInitilizer webSocketServerInitilizer,
                  @Value("${netty.server.port:8081}") int port,
                  ThreadPool threadPool) {
        this.webSocketServerInitilizer = webSocketServerInitilizer;
        this.port = port;
        this.threadPool = threadPool;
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
    public void stop() {
        if(serverChannel!=null){
            serverChannel.close();
        }
        if(group!=null){
            group.shutdownGracefully();
        }
        isRunning = false;
        threadPool.close();
        IO.println("Netty server stopped");
    }
}
