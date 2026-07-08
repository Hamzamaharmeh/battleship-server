package hamza.maharmeh.service;

import hamza.maharmeh.model.PlayerData;
import hamza.maharmeh.repository.PlayerDataRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class PlayerDataService {
    private final JwtService jwtService;
    private final PlayerDataRepository playerDataRepository;

    public PlayerDataService(JwtService jwtService,
                             PlayerDataRepository playerDataRepository) {
        this.jwtService = jwtService;
        this.playerDataRepository = playerDataRepository;
    }

    public PlayerData getDataFromToken(String token) {
        String email = jwtService.getSubject(token);
        return playerDataRepository.findById(email).orElseThrow(() -> new BadCredentialsException("No such player for this token"));
    }
}
