package fr.wayrift.paper;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

final class MiningAccess implements Listener, CommandExecutor {
    private static final String POINTS = "worlds.mining-return-points";
    private static final String DAY_ZERO = "worlds.mining-day0-until";
    private final WayRiftPlugin plugin;
    private final Clock clock;
    private final String mine;
    private final String playerWorld;
    private final ZoneId zone;
    private final LocalTime start;
    private final LocalTime end;
    private final Duration dayZeroDuration;

    MiningAccess(WayRiftPlugin plugin, Clock clock) {
        this.plugin = plugin;
        this.clock = clock;
        var config = plugin.getConfig();
        mine = config.getString("worlds.mining-world", "").strip();
        playerWorld = config.getString("worlds.player-world", "").strip();
        zone = ZoneId.of(config.getString("worlds.timezone", "Europe/Paris"));
        start = LocalTime.parse(config.getString("worlds.mining-open-start", "20:00"));
        end = LocalTime.parse(config.getString("worlds.mining-open-end", "23:00"));
        dayZeroDuration = Duration.ofHours(config.getInt("worlds.mining-day0-hours", 48));
        if (start.equals(end) || dayZeroDuration.isZero() || dayZeroDuration.isNegative()
                || !mine.isEmpty() && (playerWorld.isEmpty() || mine.equals(playerWorld)
                || mine.equals(config.getString("player.hub-world", "").strip())
                || playerWorld.equals(config.getString("player.hub-world", "").strip()))) {
            throw new IllegalArgumentException("La mine, le monde joueur et le hub doivent être distincts. Vérifier les horaires de la mine.");
        }
    }

    void start() {
        if (!mine.isEmpty()) plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (!open()) for (Player player : plugin.getServer().getOnlinePlayers()) evacuate(player);
        }, 20, 20);
    }

    private boolean open() {
        Instant now = clock.instant();
        return now.toEpochMilli() < plugin.getConfig().getLong(DAY_ZERO)
                || withinHours(now.atZone(zone).toLocalTime(), start, end);
    }

    static boolean withinHours(LocalTime now, LocalTime start, LocalTime end) {
        return start.isBefore(end) ? !now.isBefore(start) && now.isBefore(end)
                : !now.isBefore(start) || now.isBefore(end);
    }

    private boolean closedMine(Location position) {
        return !mine.isEmpty() && mine.equals(position.getWorld().getName()) && !open();
    }

    Location rpReturn(Location destination) {
        if (!closedMine(destination)) return destination;
        Location point = randomReturn();
        if (point == null) throw new IllegalStateException("Aucun point sûr configuré pour le retour depuis la mine.");
        return point;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void join(PlayerJoinEvent event) { evacuate(event.getPlayer()); }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void teleport(PlayerTeleportEvent event) {
        if (event.getTo() != null && closedMine(event.getTo())
                && !event.getFrom().getWorld().equals(event.getTo().getWorld())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("Le monde minier est fermé.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void portal(PlayerPortalEvent event) { teleport(event); }

    private void evacuate(Player player) {
        if (!closedMine(player.getLocation())) return;
        var point = randomReturn();
        if (point == null || !player.teleport(point)) {
            player.kick(net.kyori.adventure.text.Component.text("La mine est fermée et le retour est indisponible. Ouvre un ticket d’assistance."));
            return;
        }
        player.sendMessage("La mine est fermée. Tu as été ramené dans le monde joueur.");
    }

    private Location randomReturn() {
        var world = plugin.getServer().getWorld(playerWorld);
        var section = plugin.getConfig().getConfigurationSection(POINTS);
        if (world == null || section == null) return null;
        var points = new ArrayList<Location>();
        for (String id : section.getKeys(false)) {
            var row = section.getConfigurationSection(id);
            if (row == null || !row.isDouble("x") || !row.isDouble("y") || !row.isDouble("z")) continue;
            points.add(new Location(world, row.getDouble("x"), row.getDouble("y"), row.getDouble("z"),
                    (float) row.getDouble("yaw"), (float) row.getDouble("pitch")));
        }
        java.util.Collections.shuffle(points, ThreadLocalRandom.current());
        return points.stream().filter(MiningAccess::safe).findFirst().orElse(null);
    }

    private static boolean safe(Location point) {
        if (!Double.isFinite(point.getX()) || !Double.isFinite(point.getY()) || !Double.isFinite(point.getZ())) return false;
        var world = point.getWorld();
        int y = point.getBlockY();
        if (y <= world.getMinHeight() || y >= world.getMaxHeight() - 1 || !world.getWorldBorder().isInside(point)) return false;
        var feet = point.getBlock();
        var head = feet.getRelative(0, 1, 0);
        var floor = feet.getRelative(0, -1, 0);
        return feet.getType().isAir() && head.getType().isAir() && floor.getType().isOccluding()
                && floor.getType() != Material.MAGMA_BLOCK;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 2 && args[0].equals("day0") && args[1].equals("activate")) {
            if (!sender.hasPermission("wayrift.world.admin.day0")) {
                sender.sendMessage("Permission Jour 0 requise.");
            } else if (mine.isEmpty()) {
                sender.sendMessage("Configure d’abord le nom du monde minier.");
            } else if (clock.millis() < plugin.getConfig().getLong(DAY_ZERO)) {
                sender.sendMessage("Le Jour 0 est déjà actif.");
            } else {
                Instant until = clock.instant().plus(dayZeroDuration);
                plugin.getConfig().set(DAY_ZERO, until.toEpochMilli());
                plugin.saveConfig();
                sender.sendMessage("Mine ouverte en continu jusqu’au " + until.atZone(zone) + ".");
            }
            return true;
        }
        if (!sender.hasPermission("wayrift.world.admin.returns")) {
            sender.sendMessage("Permission de gestion des retours miniers requise.");
            return true;
        }
        if (args.length == 1 && args[0].equals("minage")) {
            sender.sendMessage(mine.isEmpty() ? "Monde minier désactivé." : mine + (open() ? " · ouvert" : " · fermé") + " · " + zone);
        } else if (args.length == 2 && args[0].equals("retours") && args[1].equals("liste")) {
            var section = plugin.getConfig().getConfigurationSection(POINTS);
            sender.sendMessage(section == null || section.getKeys(false).isEmpty()
                    ? "Aucun point de retour." : "Points de retour · " + String.join(", ", section.getKeys(false)));
        } else if (args.length == 3 && args[0].equals("retours") && args[2].matches("[a-z0-9_-]{1,32}")) {
            editReturn(sender, args[1], args[2]);
        } else return false;
        return true;
    }

    private void editReturn(CommandSender sender, String action, String id) {
        String path = POINTS + "." + id;
        var config = plugin.getConfig();
        if (action.equals("supprimer") && config.isSet(path)) {
            config.set(path, null);
            plugin.saveConfig();
            sender.sendMessage("Point de retour supprimé · " + id);
        } else if (action.equals("ajouter") && sender instanceof Player player) {
            var point = player.getLocation();
            if (!point.getWorld().getName().equals(playerWorld) || !safe(point)) {
                sender.sendMessage("Place-toi sur un bloc sûr du monde joueur avec deux blocs d’air.");
                return;
            }
            if (config.isSet(path)) {
                sender.sendMessage("Ce point existe déjà. Choisis un autre nom.");
                return;
            }
            config.createSection(path, Map.of("x", point.getX(), "y", point.getY(), "z", point.getZ(),
                    "yaw", (double) point.getYaw(), "pitch", (double) point.getPitch()));
            plugin.saveConfig();
            sender.sendMessage("Point de retour ajouté · " + id);
        } else sender.sendMessage("Point introuvable ou action invalide.");
    }
}
