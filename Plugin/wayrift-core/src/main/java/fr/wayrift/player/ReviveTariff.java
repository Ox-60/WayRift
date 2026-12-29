package fr.wayrift.player;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.OptionalInt;

public final class ReviveTariff {
    private ReviveTariff() {}

    public static OptionalInt automatic(Instant startedAt, Instant now, ZoneId zone) {
        int hour = startedAt.atZone(zone).getHour();
        boolean daytime = hour >= 5 && hour < 20;
        long seconds = Duration.between(startedAt, now).toSeconds() - (daytime ? 900 : 3600);
        if (seconds < 0) return OptionalInt.empty();
        int base = daytime ? 450 : 750;
        return OptionalInt.of((int) Math.round(base - base * Math.min(seconds, 7200) / 14400.0));
    }
}
