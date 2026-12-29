package fr.wayrift.paper;

import fr.wayrift.paper.api.RestraintItems;
import fr.wayrift.paper.api.RestraintItems.Tool;
import fr.wayrift.player.Restraint;
import fr.wayrift.player.Restraint.Kind;
import fr.wayrift.player.SqlRestraintRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class Prisoners {
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final SqlRestraintRepository repository;
    private final RestraintItems items;
    private final Clock clock;
    private final Map<UUID, State> states = new HashMap<>();

    Prisoners(WayRiftPlugin plugin, PlayerIdentity identity, SqlRestraintRepository repository,
            RestraintItems items, Clock clock) {
        this.plugin = plugin;
        this.identity = identity;
        this.repository = repository;
        this.items = items;
        this.clock = clock;
    }

    List<Restraint> load(UUID character) throws java.sql.SQLException { return repository.find(character); }

    void attach(Player player, UUID character, List<Restraint> restraints) {
        State state = new State(character);
        for (Restraint restraint : restraints) state.active.put(restraint.kind(), restraint);
        states.put(player.getUniqueId(), state);
        observe(player, state, null, null, clock.instant());
        updateSpeed(player, state);
    }

    void detach(Player player) {
        states.remove(player.getUniqueId());
        observeMovement(player.getUniqueId(), null);
    }

    void start() { plugin.getServer().getScheduler().runTaskTimer(plugin, this::poll, 1, 5); }

    void close() {
        states.clear();
    }

    boolean detained(Player player) {
        State state = states.get(player.getUniqueId());
        return state != null && (state.unavailable || !state.active.isEmpty() || !state.pending.isEmpty());
    }

    boolean hooded(Player player) {
        State state = states.get(player.getUniqueId());
        return state != null && state.active.containsKey(Kind.HOOD);
    }

    boolean tool(ItemStack item) { return items.identify(item) != null; }

    static boolean consumable(ItemStack item) {
        if (item == null) return false;
        Material type = item.getType();
        return type == Material.POTION || type.isEdible();
    }

    void interact(Player guard, Player target, ItemStack item) {
        Tool tool = items.identify(item);
        if (tool == null || guard.equals(target) || !near(guard.getLocation(), target.getLocation(), 4)) return;
        State guardState = states.get(guard.getUniqueId());
        State state = states.get(target.getUniqueId());
        if (guardState == null || guardState.character == null || state == null || state.character == null
                || state.unavailable || detained(guard)) return;
        if (tool == Tool.KEY) {
            release(target, state, state.active.get(Kind.CUFFS), guard);
            return;
        }
        Kind kind = tool == Tool.CUFFS ? Kind.CUFFS : Kind.HOOD;
        Restraint existing = state.active.get(kind);
        if (existing != null) {
            if (kind == Kind.HOOD && existing.guard().equals(guard.getUniqueId())) release(target, state, existing, guard);
            return;
        }
        if (!state.pending.add(kind)) return;
        var restraint = new Restraint(UUID.randomUUID(), kind, guard.getUniqueId(), null);
        identity.query(() -> { repository.apply(state.character, restraint); return null; })
                .whenComplete((ignored, error) -> plugin.onMain(() -> {
                    if (!isCurrent(target, state)) return;
                    state.pending.remove(kind);
                    if (error != null) { unavailable(target, state); return; }
                    state.active.put(kind, restraint);
                    observe(target, state, null, null, clock.instant());
                    updateSpeed(target, state);
                    target.sendMessage("Entrave posée : " + name(kind) + ".");
                }));
    }

    void removeOwn(Player target) {
        State state = states.get(target.getUniqueId());
        if (state == null || state.unavailable) return;
        Instant now = clock.instant();
        observe(target, state, null, null, now);
        boolean eligible = false;
        for (Restraint restraint : List.copyOf(state.active.values())) {
            if (!restraint.removable(now) || state.pending.contains(restraint.kind())) continue;
            eligible = true;
            release(target, state, restraint, target);
        }
        if (!eligible) target.sendMessage("Attends que le garde de l’entrave soit à plus de 15 blocs pendant 120 secondes pour les menottes, 60 pour la cagoule.");
    }

    private void release(Player target, State state, Restraint restraint, Player actor) {
        if (restraint == null || !state.pending.add(restraint.kind())) return;
        identity.query(() -> repository.release(state.character, restraint)).whenComplete((removed, error) -> plugin.onMain(() -> {
            if (!isCurrent(target, state)) return;
            state.pending.remove(restraint.kind());
            if (error != null || !removed) { unavailable(target, state); return; }
            state.active.remove(restraint.kind());
            updateSpeed(target, state);
            target.sendMessage("Entrave retirée : " + name(restraint.kind()) + ".");
            if (actor != target && actor.isOnline()) actor.sendMessage("Entrave retirée : " + name(restraint.kind()) + ".");
        }));
    }

    void observeMovement(UUID mover, Location destination) {
        Instant now = clock.instant();
        for (var entry : states.entrySet()) {
            State state = entry.getValue();
            if (!entry.getKey().equals(mover) && state.active.values().stream().noneMatch(value -> value.guard().equals(mover))) continue;
            Player prisoner = plugin.getServer().getPlayer(entry.getKey());
            if (prisoner != null) observe(prisoner, state, mover, destination, now);
        }
    }

    private void poll() {
        Instant now = clock.instant();
        for (var entry : states.entrySet()) {
            if (entry.getValue().active.isEmpty()) continue;
            Player target = plugin.getServer().getPlayer(entry.getKey());
            if (target != null) {
                observe(target, entry.getValue(), null, null, now);
                updateSpeed(target, entry.getValue());
            }
        }
    }

    private void observe(Player target, State state, UUID mover, Location destination, Instant now) {
        Location prisonerPosition = target.getUniqueId().equals(mover) ? destination : target.getLocation();
        state.active.replaceAll((kind, restraint) -> {
            Player guard = plugin.getServer().getPlayer(restraint.guard());
            Location guardPosition = restraint.guard().equals(mover) ? destination
                    : guard == null || !guard.isOnline() ? null : guard.getLocation();
            return restraint.observe(guardPosition != null && prisonerPosition != null
                    && guardPosition.getWorld().equals(prisonerPosition.getWorld())
                    && Restraint.withinGuardRange(guardPosition.distanceSquared(prisonerPosition)), now);
        });
    }

    private static boolean near(Location first, Location second, double squared) {
        return first.getWorld().equals(second.getWorld()) && first.distanceSquared(second) <= squared;
    }

    private boolean isCurrent(Player player, State state) {
        return player.isOnline() && states.get(player.getUniqueId()) == state;
    }

    private void updateSpeed(Player player, State state) {
        if (state.active.containsKey(Kind.CUFFS)
                && !player.hasPotionEffect(PotionEffectType.SLOWNESS)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 10, 0, true, false));
        }
    }

    private void unavailable(Player player, State state) {
        state.unavailable = true;
        player.sendMessage(PlayerIdentity.UNAVAILABLE);
    }

    private static String name(Kind kind) { return kind == Kind.CUFFS ? "menottes" : "cagoule"; }

    private static final class State {
        private final UUID character;
        private final Map<Kind, Restraint> active = new EnumMap<>(Kind.class);
        private final EnumSet<Kind> pending = EnumSet.noneOf(Kind.class);
        private boolean unavailable;

        private State(UUID character) { this.character = character; }
    }
}
