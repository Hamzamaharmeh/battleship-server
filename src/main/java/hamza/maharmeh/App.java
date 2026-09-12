package hamza.maharmeh;

import hamza.maharmeh.gameServer.Server;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Hello world!
 *
 */
@SpringBootApplication
@EnableAsync
public class App  {

    public static void main(String[]args)throws Exception {
        SpringApplication.run(App.class, args);
    }

}
