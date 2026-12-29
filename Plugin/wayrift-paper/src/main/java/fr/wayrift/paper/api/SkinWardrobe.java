package fr.wayrift.paper.api;

import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;

/** Adapter for an existing account-owned cosmetic catalogue. Methods run on the Paper thread. */
public interface SkinWardrobe {
    record Skin(String id, String label, boolean equipped) {}

    List<Skin> available(UUID accountId);

    /** Recheck ownership and faction eligibility before applying or saving the selection. */
    boolean equip(Player player, String skinId);
}
