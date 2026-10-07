package fr.wayrift.groups;

import fr.wayrift.groups.application.Confirmations;
import fr.wayrift.groups.domain.GroupException;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfirmationsTest {
    private final TestClock clock = new TestClock();
    private final Confirmations confirmations = new Confirmations(clock, Duration.ofSeconds(60));
    private final UUID player = UUID.randomUUID();

    @Test void tokenCanOnlyBeUsedOnceByItsOwner() {
        var pending = confirmations.request(player, UUID.randomUUID(), 0, "leave", 1);
        assertThrows(GroupException.class, () -> confirmations.consume(UUID.randomUUID(), pending.token()));
        assertEquals(pending, confirmations.consume(player, pending.token()));
        assertThrows(GroupException.class, () -> confirmations.consume(player, pending.token()));
    }

    @Test void wrongTokenDoesNotConsumeValidConfirmation() {
        var pending = confirmations.request(player, UUID.randomUUID(), 3, "dissolve", 2);
        assertThrows(GroupException.class, () -> confirmations.consume(player, "wrong"));
        assertEquals(2, confirmations.consume(player, pending.token()).steps());
    }

    @Test void expiryAndCancellationRejectAction() {
        var expired = confirmations.request(player, UUID.randomUUID(), 0, "leave", 1);
        clock.advance(60000);
        assertThrows(GroupException.class, () -> confirmations.consume(player, expired.token()));
        var pending = confirmations.request(player, UUID.randomUUID(), 0, "leave", 1);
        confirmations.clear(player);
        String token = pending.token();
        assertThrows(GroupException.class, () -> confirmations.consume(player, token));
    }

    @Test void secondStepUsesNewSingleUseToken() {
        UUID group = UUID.randomUUID();
        var first = confirmations.request(player, group, 2, "dissolve", 2);
        var consumed = confirmations.consume(player, first.token());
        var second = confirmations.request(player, group, consumed.revision(), consumed.action(), consumed.steps() - 1);
        assertNotEquals(first.token(), second.token());
        assertEquals(1, second.steps());
        assertThrows(GroupException.class, () -> confirmations.consume(player, first.token()));
        assertEquals(second, confirmations.consume(player, second.token()));
    }
}
