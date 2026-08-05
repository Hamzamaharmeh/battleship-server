package hamza.maharmeh.gameServer;

import hamza.maharmeh.gameServer.game.GameFactory;
import hamza.maharmeh.gameServer.game.GameType;
import hamza.maharmeh.gameServer.game.MatchMaking;
import hamza.maharmeh.gameServer.game.battleship.BattleshipGame;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServerConfiguration {

    @Bean
    public MatchMaking matchMaking(GameFactory gameFactory) {
        return new MatchMaking(gameFactory);
    }

    @Bean
    public GameFactory gameFactory() {
        GameFactory gameFactory = new GameFactory();
        gameFactory.registerGame(GameType.BATTLESHIP, BattleshipGame::new);
        return gameFactory;
    }

}
