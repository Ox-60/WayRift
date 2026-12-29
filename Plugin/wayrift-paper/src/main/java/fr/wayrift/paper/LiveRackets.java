package fr.wayrift.paper;

import fr.wayrift.player.SqlBodyRepository;
import fr.wayrift.player.SqlBodyRepository.Recovery;
import fr.wayrift.player.SqlBodyRepository.Slot;
import fr.wayrift.player.SqlComaRepository.Coma;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class LiveRackets {
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final PlayerComa coma;
    private final SqlBodyRepository storage;
    private final OfflineBodies bodies;
    private final Clock clock;
    private final Prisoners prisoners;
    private final Map<UUID, Instant> sneakingSince = new HashMap<>();
    private final Map<UUID, Inspection> inspections = new HashMap<>();

    LiveRackets(WayRiftPlugin plugin, PlayerIdentity identity, PlayerComa coma,
            SqlBodyRepository storage, OfflineBodies bodies, Clock clock, Prisoners prisoners) {
        this.plugin = plugin;
        this.identity = identity;
        this.coma = coma;
        this.storage = storage;
        this.bodies = bodies;
        this.clock = clock;
        this.prisoners = prisoners;
    }

    void sneak(Player player, boolean active) {
        if (active) sneakingSince.putIfAbsent(player.getUniqueId(), clock.instant());
        else sneakingSince.remove(player.getUniqueId());
    }

    void quit(Player player) {
        UUID account = player.getUniqueId();
        sneakingSince.remove(account);
        inspections.remove(account);
        inspections.values().removeIf(inspection -> inspection.target.equals(account));
    }

    boolean inspect(Player actor, Player target, boolean down) {
        if (!down && actor.getInventory().getItemInMainHand().getType() != Material.SPYGLASS) return false;
        UUID character = coma.racketCharacter(actor, false);
        if (!coma.canLoot(actor, character) || coma.racketCharacter(target, down) == null || actor.equals(target)
                || !(down ? coma.nearDown(actor, target) : near(actor, target))) return true;
        if (!down && !conditions(actor, target)) {
            actor.sendMessage("Place-toi derrière la cible à deux blocs maximum. Elle doit avoir les mains vides et rester accroupie deux secondes.");
            return true;
        }
        Instant now = clock.instant();
        inspections.values().removeIf(inspection -> !now.isBefore(inspection.expires));
        Inspection existing = inspections.get(actor.getUniqueId());
        if (existing != null && existing.target.equals(target.getUniqueId()) && existing.down == down) {
            if (existing.accepted) showChoices(actor, existing, target);
            else actor.sendMessage("La cible doit encore répondre à l’inspection.");
            return true;
        }
        var candidates = new ArrayList<Integer>();
        ItemStack[] inventory = target.getInventory().getContents();
        for (int index = 0; index < inventory.length; index++) if (!empty(inventory[index])) candidates.add(index);
        if (candidates.isEmpty()) { actor.sendMessage("Aucun objet à examiner."); return true; }
        UUID targetCharacter = coma.racketCharacter(target, down);
        if (!down) {
            // Stable for the life of the character, including reconnects and restarts.
            var slots = new ArrayList<Integer>();
            for (int index = 0; index < inventory.length; index++) slots.add(index);
            java.util.Collections.shuffle(slots, new java.util.Random(
                    targetCharacter.getMostSignificantBits() ^ targetCharacter.getLeastSignificantBits()));
            candidates.removeAll(slots.subList(0, Math.max(1, inventory.length / 4)));
        }
        var revealed = new LinkedHashMap<Integer, ItemStack>();
        for (int index : candidates) revealed.put(index, inventory[index].asQuantity(1));
        Coma episode = down ? coma.downEpisode(target) : null;
        if (down && episode == null) return true;
        var inspection = new Inspection(target.getUniqueId(), coma.racketCharacter(target, down), down, episode,
                revealed, now.plusSeconds(down ? 900 : 30));
        inspections.put(actor.getUniqueId(), inspection);
        bodies.collect(actor, character);
        if (down) showChoices(actor, inspection, target);
        else {
            target.sendMessage(Component.text(actor.getName() + " demande à inspecter ton inventaire. ")
                    .append(OfflineBodies.choice("[Accepter] ", action("accord", actor.getUniqueId(), inspection.token)))
                    .append(OfflineBodies.choice("[Refuser]", action("refus", actor.getUniqueId(), inspection.token))));
        }
        return true;
    }

    private static String action(String verb, UUID actor, UUID token) {
        return "/wayrift:coma " + verb + " " + actor + " " + token;
    }

    void answer(Player target, UUID actorId, UUID token, boolean accept) {
        Inspection inspection = inspections.get(actorId);
        Player actor = plugin.getServer().getPlayer(actorId);
        if (inspection == null || inspection.down || inspection.accepted || !inspection.token.equals(token)
                || !inspection.target.equals(target.getUniqueId()) || !clock.instant().isBefore(inspection.expires)) return;
        if (!accept) {
            inspections.remove(actorId, inspection);
            if (actor != null) actor.sendMessage("La cible a refusé l’inspection.");
            target.sendMessage("Inspection refusée.");
            return;
        }
        if (actor == null || !near(actor, target) || !conditions(actor, target)
                || actor.getInventory().getItemInMainHand().getType() != Material.SPYGLASS
                || !coma.canLoot(actor, coma.racketCharacter(actor, false))
                || !inspection.character.equals(coma.racketCharacter(target, false))) return;
        inspection.accepted = true;
        showChoices(actor, inspection, target);
        inspections.remove(actorId, inspection);
    }

    private void showChoices(Player actor, Inspection inspection, Player target) {
        if (!inspection.down) {
            actor.sendMessage(prisoners.hooded(target) ? "Objets repérés sur une personne cagoulée :" : "Objets repérés :");
        }
        for (var entry : inspection.revealed.entrySet()) {
            int slot = entry.getKey();
            ItemStack item = target.getInventory().getItem(slot);
            if (empty(item) || !item.isSimilar(entry.getValue())) continue;
            String prefix = "/wayrift:coma prendre-vivant " + inspection.token + " " + slot + " ";
            Component text = label(item);
            if (!inspection.down) { actor.sendMessage(text); continue; }
            if (inspection.down) text = text.append(Component.text(" ×" + item.getAmount()));
            actor.sendMessage(text.append(Component.space()).append(OfflineBodies.choice("[1] ", prefix + "un"))
                    .append(OfflineBodies.choice("[Moitié] ", prefix + "moitie")).append(OfflineBodies.choice("[Pile]", prefix + "pile")));
        }
    }

    void take(Player actor, UUID token, int index, String amount) {
        if (!List.of("un", "moitie", "pile").contains(amount)) return;
        Inspection inspection = inspections.get(actor.getUniqueId());
        if (inspection == null || !inspection.down || !inspection.token.equals(token)
                || !clock.instant().isBefore(inspection.expires) || !inspection.revealed.containsKey(index)) return;
        UUID recipient = coma.racketCharacter(actor, false);
        Player target = plugin.getServer().getPlayer(inspection.target);
        if (!coma.canLoot(actor, recipient) || target == null || !coma.nearDown(actor, target)
                || !inspection.character.equals(coma.racketCharacter(target, inspection.down))) return;
        Coma episode = inspection.episode;
        if (episode != null && !episode.equals(coma.downEpisode(target))) return;
        target.closeInventory();
        ItemStack current = target.getInventory().getItem(index);
        if (empty(current) || !current.isSimilar(inspection.revealed.get(index))) return;
        int count = amount.equals("un") ? 1 : amount.equals("moitie") ? Math.max(1, current.getAmount() / 2) : current.getAmount();
        ItemStack taken = current.asQuantity(count);
        if (!OfflineBodies.fits(actor, taken)) { actor.sendMessage("Ton inventaire est plein."); return; }
        byte[] remainder = count == current.getAmount() ? null : current.asQuantity(current.getAmount() - count).serializeAsBytes();
        Slot replace = new Slot(index, remainder);
        byte[] payload = taken.serializeAsBytes();
        UUID transfer = UUID.randomUUID();
        if (!coma.beginInventoryTransfer(target, inspection.character, inspection.down, transfer)) return;
        try { target.saveData(); }
        catch (RuntimeException error) {
            coma.endInventoryTransfer(target, transfer);
            actor.sendMessage(PlayerIdentity.UNAVAILABLE);
            return;
        }
        UUID source = episode == null ? inspection.token : episode.episode();
        UUID actorId = actor.getUniqueId();
        identity.query(() -> storage.takeLive(source, episode, actorId, inspection.target,
                recipient, inspection.character, replace, payload, clock.instant())).whenComplete((receipt, error) -> plugin.onMain(() -> {
                    if (error instanceof IllegalStateException || error == null && receipt.isEmpty()) {
                        coma.endInventoryTransfer(target, transfer);
                        if (!target.isOnline() && episode != null) bodies.disconnect(target, episode);
                        if (actor.isOnline()) actor.sendMessage(error == null ? "Cette fouille a expiré." : error.getMessage());
                        return;
                    }
                    if (error != null) {
                        if (actor.isOnline()) actor.sendMessage(PlayerIdentity.UNAVAILABLE);
                        return;
                    }
                    var durable = receipt.orElseThrow();
                    if (target.isOnline() && coma.inventoryTransferInProgress(target, transfer)) {
                        try {
                            OfflineBodies.apply(target, replace);
                            target.saveData();
                        } catch (RuntimeException failure) {
                            target.sendMessage(PlayerIdentity.UNAVAILABLE);
                            return;
                        }
                        identity.query(() -> { storage.liveRestored(inspection.character, durable.id()); return null; })
                                .whenComplete((ignored, failure) -> plugin.onMain(() -> {
                                    if (failure == null) {
                                        coma.endInventoryTransfer(target, transfer);
                                        if (episode != null && plugin.getServer().getPlayer(inspection.target) == null) {
                                            bodies.disconnect(target, episode);
                                        }
                                    }
                                }));
                    } else if (episode != null && plugin.getServer().getPlayer(inspection.target) == null) {
                        bodies.disconnect(target, episode, new Recovery(durable.id(), replace));
                    }
                    if (actor.isOnline() && coma.canLoot(actor, recipient)) bodies.grant(actor, recipient, durable);
                }));
    }

    private boolean conditions(Player actor, Player target) {
        Instant start = sneakingSince.get(target.getUniqueId());
        if (start == null || !target.isSneaking() || clock.instant().isBefore(start.plusSeconds(2))
                || !empty(target.getInventory().getItemInMainHand()) || !empty(target.getInventory().getItemInOffHand())) return false;
        var forward = target.getLocation().getDirection().setY(0);
        var offset = actor.getLocation().toVector().subtract(target.getLocation().toVector()).setY(0);
        return forward.dot(offset) < 0;
    }

    private static boolean near(Player first, Player second) {
        return first.getWorld().equals(second.getWorld()) && first.getLocation().distanceSquared(second.getLocation()) <= 4;
    }

    private static boolean empty(ItemStack item) { return item == null || item.getType().isAir(); }
    private static Component label(ItemStack item) { return Component.translatable(item.getType().translationKey()); }

    private static final class Inspection {
        private final UUID token = UUID.randomUUID();
        private final UUID target;
        private final UUID character;
        private final boolean down;
        private final Coma episode;
        private final Map<Integer, ItemStack> revealed;
        private Instant expires;
        private boolean accepted;

        private Inspection(UUID target, UUID character, boolean down, Coma episode,
                Map<Integer, ItemStack> revealed, Instant expires) {
            this.target = target;
            this.character = character;
            this.down = down;
            this.episode = episode;
            this.revealed = revealed;
            this.expires = expires;
            this.accepted = down;
        }
    }
}
