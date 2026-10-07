package fr.wayrift.groups.application;

import fr.wayrift.groups.domain.GroupException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

public final class Confirmations {
    public record Pending(UUID groupId, long revision, String action, String token, long expiresAt, int steps) {}
    private final Map<UUID, Pending> pending = new HashMap<>();
    private final Clock clock;
    private final Duration lifetime;
    private final SecureRandom random = new SecureRandom();

    public Confirmations(Clock clock, Duration lifetime) {
        if (lifetime.isZero() || lifetime.isNegative()) throw new IllegalArgumentException("Durée de confirmation invalide");
        this.clock = clock;
        this.lifetime = lifetime;
    }
    public synchronized Pending request(UUID player, UUID groupId, long revision, String action, int steps) {
        if (steps < 1) throw new IllegalArgumentException("Nombre de confirmations invalide");
        byte[] bytes = new byte[6];
        random.nextBytes(bytes);
        Pending value = new Pending(groupId, revision, action, HexFormat.of().formatHex(bytes),
                clock.millis() + lifetime.toMillis(), steps);
        pending.put(player, value);
        return value;
    }
    public synchronized Pending consume(UUID player, String token) {
        Pending value = pending.get(player);
        if (value == null || value.expiresAt() <= clock.millis()) {
            pending.remove(player);
            throw new GroupException("confirmation-expired", "Confirmation absente ou expirée. Relancez la commande.");
        }
        if (!value.token().equals(token)) throw new GroupException("confirmation-invalid", "Code de confirmation incorrect.");
        pending.remove(player);
        return value;
    }
    public synchronized void clear(UUID player) { pending.remove(player); }
}
