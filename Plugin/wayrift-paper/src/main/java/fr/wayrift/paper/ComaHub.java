package fr.wayrift.paper;

import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

final class ComaHub {
    private final WayRiftPlugin plugin;
    private final String world;
    private final NamespacedKey returnKey;
    private UUID transferring;

    ComaHub(WayRiftPlugin plugin) {
        this.plugin = plugin;
        this.world = plugin.getConfig().getString("player.hub-world", "").strip();
        this.returnKey = new NamespacedKey(plugin, "hub_return");
    }

    boolean contains(Location location) {
        return !world.isEmpty() && location.getWorld().getName().equals(world);
    }

    boolean transferring(Player player) { return player.getUniqueId().equals(transferring); }

    Location origin(Player player) {
        String saved = player.getPersistentDataContainer().get(returnKey, PersistentDataType.STRING);
        if (saved == null) return null;
        String[] parts = saved.split(";");
        var destination = plugin.getServer().getWorld(UUID.fromString(parts[0]));
        if (destination == null) throw new IllegalStateException("Le monde de retour RP est indisponible.");
        return new Location(destination, Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3]), Float.parseFloat(parts[4]), Float.parseFloat(parts[5]));
    }

    void enter(Player player) {
        if (world.isEmpty() || contains(player.getLocation())) return;
        var destination = plugin.getServer().getWorld(world);
        if (destination == null) {
            player.sendMessage("Le hub est indisponible. Le coma continue sur place.");
            return;
        }
        var data = player.getPersistentDataContainer();
        if (origin(player) == null) {
            Location from = player.getLocation();
            data.set(returnKey, PersistentDataType.STRING, String.join(";", from.getWorld().getUID().toString(),
                    Double.toString(from.getX()), Double.toString(from.getY()), Double.toString(from.getZ()),
                    Float.toString(from.getYaw()), Float.toString(from.getPitch())));
            player.saveData();
        }
        teleport(player, destination.getSpawnLocation());
        player.saveData();
        player.sendMessage("Tu es au hub pendant ton coma. Tu recevras ici ton choix de réanimation.");
    }

    void leave(Player player) {
        Location destination = origin(player);
        if (destination == null) {
            if (contains(player.getLocation())) throw new IllegalStateException("Le point de retour RP est absent.");
            return;
        }
        teleport(player, plugin.miningReturn(destination));
        player.getPersistentDataContainer().remove(returnKey);
        player.saveData();
    }

    private void teleport(Player player, Location destination) {
        transferring = player.getUniqueId();
        try {
            if (!player.teleport(destination)) throw new IllegalStateException("Le transfert du hub a été refusé.");
        } finally {
            transferring = null;
        }
    }
}
