package fr.wayrift.player;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record Restraint(UUID id, Kind kind, UUID guard, Instant awaySince) {
    public enum Kind { CUFFS, HOOD }

    public static boolean withinGuardRange(double distanceSquared) { return distanceSquared <= 225; }

    public Restraint observe(boolean guardNear, Instant now) {
        Instant observed = guardNear ? null : awaySince == null ? now : awaySince;
        return java.util.Objects.equals(awaySince, observed) ? this : new Restraint(id, kind, guard, observed);
    }

    public boolean removable(Instant now) {
        return awaySince != null && Duration.between(awaySince, now).compareTo(Duration.ofSeconds(kind == Kind.CUFFS ? 120 : 60)) >= 0;
    }
}
