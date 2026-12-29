package fr.wayrift.paper;

import java.util.Locale;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;

final class IdentityGate implements Listener {
    private static final Set<String> ALLOWED = Set.of("personnage", "wayrift:personnage", "msg",
            "coma", "wayrift:coma", "wipe", "wayrift:wipe");
    private final PlayerIdentity identity;

    IdentityGate(PlayerIdentity identity) { this.identity = identity; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void command(PlayerCommandPreprocessEvent event) {
        if (!identity.awaiting(event.getPlayer())) return;
        String label = event.getMessage().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (label.startsWith("/")) label = label.substring(1);
        if (ALLOWED.contains(label)) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage("Termine ton inscription RP dans le chat.");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void move(PlayerMoveEvent event) {
        if (!identity.awaiting(event.getPlayer())) return;
        var target = event.getTo();
        if (target == null || !event.hasChangedPosition()) return;
        var origin = event.getFrom().clone();
        origin.setYaw(target.getYaw());
        origin.setPitch(target.getPitch());
        event.setTo(origin);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void damage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player target && identity.awaiting(target)
                || event instanceof EntityDamageByEntityEvent attack && attack.getDamager() instanceof Player actor && identity.awaiting(actor)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true) public void interact(PlayerInteractEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void interactEntity(PlayerInteractEntityEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void place(BlockPlaceEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void breakBlock(BlockBreakEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void consume(PlayerItemConsumeEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void swap(org.bukkit.event.player.PlayerSwapHandItemsEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void drop(PlayerDropItemEvent event) { if (identity.awaiting(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void pickup(EntityPickupItemEvent event) { if (event.getEntity() instanceof Player player && identity.awaiting(player)) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void click(InventoryClickEvent event) { if (event.getWhoClicked() instanceof Player player && identity.awaiting(player)) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void drag(InventoryDragEvent event) { if (event.getWhoClicked() instanceof Player player && identity.awaiting(player)) event.setCancelled(true); }
}
