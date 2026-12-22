package hamza.maharmeh.util;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import com.github.benmanes.caffeine.cache.Policy;
import com.github.benmanes.caffeine.cache.Scheduler;
import hamza.maharmeh.gameServer.game.api.PlayerInfo;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public class ReconnectTokens {

    private static final Duration NEVER = Duration.ofNanos(Long.MAX_VALUE);

    private final Cache<String, PlayerInfo> tokenPlayers;
    private final Map<String, String> playerTokens = new ConcurrentHashMap<>();
    private final Policy.VarExpiration<String, PlayerInfo> expiration;
    private final long expirationSeconds;

    public ReconnectTokens(long expirationSeconds, Executor executor) {
        this.expirationSeconds = expirationSeconds;
        this.tokenPlayers = Caffeine.newBuilder()
                .executor(executor)
                .scheduler(Scheduler.systemScheduler())
                .expireAfter(new Expiry<String, PlayerInfo>() {
                    @Override
                    public long expireAfterCreate(String token, PlayerInfo player, long currentTime) {
                        return Long.MAX_VALUE;
                    }

                    @Override
                    public long expireAfterUpdate(String token, PlayerInfo player, long currentTime, long currentDuration) {
                        return currentDuration;
                    }

                    @Override
                    public long expireAfterRead(String token, PlayerInfo player, long currentTime, long currentDuration) {
                        return Long.MAX_VALUE;
                    }
                })
                .evictionListener((token, player, cause) -> {
                    if (player != null) playerTokens.remove(player.id(), token);
                })
                .build();
        this.expiration = tokenPlayers.policy().expireVariably().orElseThrow();
    }

    public synchronized String issue(PlayerInfo player) {
        String existing = playerTokens.get(player.id());
        if (existing != null && tokenPlayers.getIfPresent(existing) != null) {
            tokenPlayers.put(existing, player);
            expiration.setExpiresAfter(existing, NEVER);
            return existing;
        }
        String token = UUID.randomUUID().toString();
        tokenPlayers.put(token, player);
        playerTokens.put(player.id(), token);
        return token;
    }

    public synchronized void startExpiration(String token) {
        expiration.setExpiresAfter(token, Duration.ofSeconds(expirationSeconds));
    }

    public Optional<PlayerInfo> player(String token) {
        return Optional.ofNullable(tokenPlayers.getIfPresent(token));
    }
}
