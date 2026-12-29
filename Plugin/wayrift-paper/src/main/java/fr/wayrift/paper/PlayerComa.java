package fr.wayrift.paper;

import fr.wayrift.identity.CharacterIdentity;
import fr.wayrift.player.ReviveTariff;
import fr.wayrift.player.SqlComaRepository;
import fr.wayrift.player.SqlComaRepository.Coma;
import fr.wayrift.player.SqlComaRepository.Mode;
import fr.wayrift.player.SqlBodyRepository.Slot;
import fr.wayrift.player.SqlBodyRepository;
import fr.wayrift.player.SqlBodyRepository.Recovery;
import fr.wayrift.player.Restraint;
import fr.wayrift.player.SqlWipeRepository;
import fr.wayrift.player.SqlWipeRepository.Job;
import fr.wayrift.player.SqlWipeRepository.InventoryWipe;
import fr.wayrift.paper.api.GroupsApi;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.inventory.EquipmentSlot;

final class PlayerComa implements Listener, CommandExecutor {
    private enum Phase { LOADING, HEALTHY, SAVING, DOWN, REVIVING, WIPING, UNAVAILABLE }

    private static final class Session {
        private UUID characterId;
        private Coma coma;
        private Phase phase = Phase.LOADING;
        private boolean automaticQuoted;
        private UUID racketTransfer;
        private boolean identityRequired;
        private boolean showHubBody;
        private Phase phaseBeforeWipe;
    }

    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final SqlComaRepository repository;
    private final Clock clock;
    private final ZoneId zone;
    private final int requestSeconds;
    private final OfflineBodies bodies;
    private final ComaHub hub;
    private final LiveRackets rackets;
    private final Prisoners prisoners;
    private final PlayerWipes wipes;
    private final Map<UUID, Session> sessions = new HashMap<>();
    private final Map<UUID, Aid> requests = new HashMap<>();

    PlayerComa(WayRiftPlugin plugin, PlayerIdentity identity, SqlComaRepository repository, Clock clock,
            ZoneId zone, int requestSeconds, OfflineBodies bodies, SqlBodyRepository bodyRepository, Prisoners prisoners,
            GroupsApi groups, SqlWipeRepository wipeRepository) {
        this.plugin = plugin;
        this.identity = identity;
        this.repository = repository;
        this.clock = clock;
        this.zone = zone;
        this.bodies = bodies;
        this.hub = bodies.hub();
        this.prisoners = prisoners;
        this.rackets = new LiveRackets(plugin, identity, this, bodyRepository, bodies, clock, prisoners);
        this.wipes = new PlayerWipes(plugin, identity, this, groups, wipeRepository, clock);
        if (requestSeconds < 1 || requestSeconds > 600) throw new IllegalArgumentException("Délai de réponse aux soins invalide.");
        this.requestSeconds = requestSeconds;
    }

    @EventHandler public void join(PlayerJoinEvent event) { reload(event.getPlayer()); }

    void reload(Player player) {
        UUID accountId = player.getUniqueId();
        boolean hadBody = bodies.hasBody(accountId);
        bodies.remove(accountId);
        requests.remove(accountId);
        rackets.quit(player);
        prisoners.detach(player);
        Session session = new Session();
        session.showHubBody = hadBody;
        sessions.put(accountId, session);
        identity.activeCharacter(accountId).thenCompose(profile -> {
            UUID characterId = profile.map(CharacterIdentity::characterId).orElse(null);
            return identity.query(() -> {
                Job wipe = wipes.pending(accountId);
                if (wipe != null) return new Loaded(wipe.character(), null, null, null, List.of(), wipe, null, false);
                Coma coma = characterId == null ? null : repository.find(characterId).orElse(null);
                return new Loaded(characterId, coma, coma == null ? null : bodies.contents(coma).orElse(null),
                        characterId == null ? null : bodies.recovery(characterId),
                        characterId == null ? List.of() : prisoners.load(characterId), null, wipes.lastInventory(accountId),
                        profile.map(CharacterIdentity::identityRequired).orElse(false));
            });
        }).whenComplete((loaded, error) -> plugin.onMain(() -> {
            if (!current(player, session)) return;
            if (error != null) {
                fail(player, session);
                return;
            }
            session.characterId = loaded.characterId();
            session.coma = loaded.coma();
            session.identityRequired = loaded.identityRequired();
            if (loaded.wipe() != null) {
                session.phase = Phase.WIPING;
                wipes.run(loaded.wipe());
                return;
            }
            prisoners.attach(player, loaded.characterId(), loaded.restraints());
            if (session.identityRequired) player.sendMessage(PlayerIdentity.recreationMessage());
            try {
                if (wipes.reconcileInventory(player, loaded.lastInventory())) player.saveData();
            } catch (RuntimeException failure) { fail(player, session); return; }
            if (loaded.inventory() == null && loaded.recovery() == null) {
                resume(player, session);
                return;
            }
            try {
                if (loaded.inventory() != null) bodies.restore(player, loaded.inventory());
                if (loaded.recovery() != null) {
                    OfflineBodies.apply(player, loaded.recovery().remainder());
                    player.saveData();
                }
            }
            catch (RuntimeException failure) { fail(player, session); return; }
            identity.query(() -> {
                if (loaded.inventory() != null) bodies.restored(loaded.coma());
                if (loaded.recovery() != null) bodies.recovered(loaded.characterId(), loaded.recovery().receipt());
                return null;
            })
                    .whenComplete((ignored, failure) -> plugin.onMain(() -> {
                        if (!current(player, session)) return;
                        if (failure != null) fail(player, session);
                        else resume(player, session);
                    }));
        }));
    }

    private void resume(Player player, Session session) {
        if (session.coma == null) {
            try { hub.leave(player); }
            catch (RuntimeException error) { fail(player, session); return; }
            session.phase = Phase.HEALTHY;
            if (session.characterId != null) bodies.collect(player, session.characterId);
        } else if (session.coma.revived()) deliver(player, session, session.coma.reviveMode());
        else enteredComa(player, session);
    }

    void characterCreated(Player player, UUID characterId) {
        if (!plugin.getConfig().getBoolean("player.coma-enabled", false)) return;
        Session session = sessions.get(player.getUniqueId());
        if (session != null && characterId.equals(session.characterId)) {
            if (session.phase != Phase.WIPING && session.identityRequired) {
                session.identityRequired = false;
                if (session.phase == Phase.HEALTHY) bodies.collect(player, characterId);
            }
            return;
        }
        if (session == null || session.phase == Phase.HEALTHY || session.phase == Phase.LOADING) {
            Session updated = new Session();
            updated.characterId = characterId;
            updated.phase = Phase.HEALTHY;
            sessions.put(player.getUniqueId(), updated);
            prisoners.attach(player, characterId, List.of());
        }
    }

    @EventHandler public void quit(PlayerQuitEvent event) {
        UUID accountId = event.getPlayer().getUniqueId();
        Session session = sessions.remove(accountId);
        prisoners.detach(event.getPlayer());
        rackets.quit(event.getPlayer());
        requests.remove(accountId);
        requests.values().removeIf(request -> request.healerAccount.equals(accountId));
        if (session != null && session.racketTransfer == null && (session.phase == Phase.DOWN || session.phase == Phase.SAVING || session.phase == Phase.REVIVING)
                && !plugin.getServer().isStopping()) bodies.disconnect(event.getPlayer(), session.coma);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void sneak(org.bukkit.event.player.PlayerToggleSneakEvent event) {
        rackets.sneak(event.getPlayer(), event.isSneaking());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void damage(EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent attack && attack.getDamager() instanceof Player attacker && restricted(attacker)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getEntity() instanceof Player player)) return;
        Session session = sessions.get(player.getUniqueId());
        if (session == null) return;
        if (session.phase != Phase.HEALTHY || session.racketTransfer != null) {
            event.setCancelled(true);
            return;
        }
        if (session.characterId == null || event.getFinalDamage() < player.getHealth()) return;
        event.setCancelled(true);
        session.phase = Phase.SAVING;
        session.showHubBody = true;
        session.automaticQuoted = false;
        session.coma = new Coma(session.characterId, UUID.randomUUID(), clock.instant(), false);
        Coma coma = session.coma;
        identity.query(() -> {
            repository.down(coma);
            return null;
        }).whenComplete((ignored, error) -> plugin.onMain(() -> {
            if (!current(player, session)) return;
            if (error != null) fail(player, session);
            else enteredComa(player, session);
        }));
        player.closeInventory();
        if (player.isInsideVehicle()) player.leaveVehicle();
        player.setVelocity(new org.bukkit.util.Vector());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void move(PlayerMoveEvent event) {
        if (!locked(event.getPlayer()) || event.getTo() == null) return;
        Session session = sessions.get(event.getPlayer().getUniqueId());
        if (session.phase == Phase.DOWN && hub.contains(event.getFrom()) && hub.contains(event.getTo())) {
            if (event.getTo().getY() < event.getTo().getWorld().getMinHeight()) {
                event.setTo(event.getTo().getWorld().getSpawnLocation());
            }
            return;
        }
        var from = event.getFrom();
        var to = event.getTo();
        if (from.getWorld() != to.getWorld() || from.getX() != to.getX()
                || from.getY() != to.getY() || from.getZ() != to.getZ()) {
            if (event instanceof org.bukkit.event.player.PlayerTeleportEvent) return;
            from = from.clone();
            from.setYaw(to.getYaw());
            from.setPitch(to.getPitch());
            event.setTo(from);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void protectHubTeleport(org.bukkit.event.player.PlayerTeleportEvent event) {
        if (event.getTo() == null || hub.transferring(event.getPlayer())) return;
        boolean fromHub = hub.contains(event.getFrom());
        boolean toHub = hub.contains(event.getTo());
        if (fromHub != toHub || fromHub && event.getCause() != org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.PLUGIN) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void protectHubPortal(org.bukkit.event.player.PlayerPortalEvent event) {
        protectHubTeleport(event);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void observePrisonerMovement(PlayerMoveEvent event) {
        var to = event.getTo();
        if (to == null) return;
        var from = event.getFrom();
        if (!from.getWorld().equals(to.getWorld()) || from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ()) {
            prisoners.observeMovement(event.getPlayer().getUniqueId(), to);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void observePrisonerTeleport(org.bukkit.event.player.PlayerTeleportEvent event) {
        if (event.getTo() != null) prisoners.observeMovement(event.getPlayer().getUniqueId(), event.getTo());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void interact(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Session session = sessions.get(player.getUniqueId());
        if (locked(player) || session != null && session.identityRequired) { event.setCancelled(true); return; }
        if (prisoners.detained(player)) {
            boolean rightClick = event.getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_AIR
                    || event.getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK;
            if (!rightClick || !Prisoners.consumable(event.getItem())) { event.setCancelled(true); return; }
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
        } else if (prisoners.tool(event.getItem())) event.setCancelled(true);
    }
    @EventHandler(ignoreCancelled = true) public void interactEntity(PlayerInteractEntityEvent event) {
        Player actor = event.getPlayer();
        if (restricted(actor)) { event.setCancelled(true); return; }
        if (event.getHand() == EquipmentSlot.HAND && event.getRightClicked() instanceof Player prisoner
                && prisoners.tool(actor.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            Session target = sessions.get(prisoner.getUniqueId());
            if (canLoot(actor, racketCharacter(actor, false)) && target != null && target.racketTransfer == null
                    && (target.phase == Phase.HEALTHY || target.phase == Phase.DOWN)) {
                prisoners.interact(actor, prisoner, actor.getInventory().getItemInMainHand());
            }
            return;
        }
        var body = bodies.byEntity(event.getRightClicked().getUniqueId());
        boolean down = event.getRightClicked() instanceof Player target && sessions.get(target.getUniqueId()) != null
                && sessions.get(target.getUniqueId()).phase == Phase.DOWN;
        if (body == null && !down) {
            if (event.getHand() == EquipmentSlot.HAND && event.getRightClicked() instanceof Player target
                    && rackets.inspect(actor, target, false)) event.setCancelled(true);
            return;
        }
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (body != null) {
            Session helper = sessions.get(actor.getUniqueId());
            if (helper == null || !canLoot(actor, helper.characterId)) return;
            if (body.live()) {
                Player patient = plugin.getServer().getPlayer(body.account());
                if (patient == null || !bodies.reachable(actor, body)) return;
                if (actor.isSneaking()) beginAid(actor, patient);
                else rackets.inspect(actor, patient, true);
            } else if (actor.isSneaking()) offlineAid(actor, helper, body);
            else {
                bodies.collect(actor, helper.characterId);
                bodies.inspect(actor, body);
            }
        } else if (actor.isSneaking()) beginAid(actor, (Player) event.getRightClicked());
        else rackets.inspect(actor, (Player) event.getRightClicked(), true);
    }
    @EventHandler(ignoreCancelled = true) public void protectBody(org.bukkit.event.player.PlayerArmorStandManipulateEvent event) {
        if (bodies.byEntity(event.getRightClicked().getUniqueId()) != null) event.setCancelled(true);
    }
    @EventHandler public void loadBodies(org.bukkit.event.world.ChunkLoadEvent event) {
        bodies.chunk(event.getChunk(), true);
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void unloadBodies(org.bukkit.event.world.ChunkUnloadEvent event) {
        bodies.chunk(event.getChunk(), false);
    }
    @EventHandler(ignoreCancelled = true) public void drop(PlayerDropItemEvent event) { if (restricted(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void pickup(EntityPickupItemEvent event) { if (event.getEntity() instanceof Player player && restricted(player)) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void swap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!restricted(player)) return;
        event.setCancelled(true);
        if (!locked(player) && prisoners.detained(player) && player.isSneaking()) prisoners.removeOwn(player);
    }
    @EventHandler(ignoreCancelled = true) public void consume(org.bukkit.event.player.PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Session session = sessions.get(player.getUniqueId());
        if (locked(player) || session != null && session.identityRequired
                || prisoners.detained(player) && !Prisoners.consumable(event.getItem())) event.setCancelled(true);
    }
    @EventHandler(ignoreCancelled = true) public void click(InventoryClickEvent event) { if (event.getWhoClicked() instanceof Player player && restricted(player)) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void drag(InventoryDragEvent event) { if (event.getWhoClicked() instanceof Player player && restricted(player)) event.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void place(BlockPlaceEvent event) { if (restricted(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true) public void breakBlock(BlockBreakEvent event) { if (restricted(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void fill(org.bukkit.event.player.PlayerBucketFillEvent event) { if (restricted(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void empty(org.bukkit.event.player.PlayerBucketEmptyEvent event) { if (restricted(event.getPlayer())) event.setCancelled(true); }
    @EventHandler(ignoreCancelled = true) public void shoot(org.bukkit.event.entity.EntityShootBowEvent event) { if (event.getEntity() instanceof Player player && restricted(player)) event.setCancelled(true); }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void restrictCommand(PlayerCommandPreprocessEvent event) {
        if (!restricted(event.getPlayer())) return;
        String label = event.getMessage().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (label.startsWith("/")) label = label.substring(1);
        if (label.equals("msg") || label.equals("coma") || label.equals("wayrift:coma")
                || label.equals("wipe") || label.equals("wayrift:wipe")) return;
        Session session = sessions.get(event.getPlayer().getUniqueId());
        if (session != null && session.phase == Phase.DOWN && hub.contains(event.getPlayer().getLocation())
                && (label.equals("hubcompte") || label.equals("wayrift:hubcompte")
                    || label.equals("personnage") || label.equals("wayrift:personnage"))) return;
        if (session != null && session.phase != Phase.WIPING && (session.identityRequired || identity.awaiting(event.getPlayer()))
                && (label.equals("personnage") || label.equals("wayrift:personnage"))) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage(session != null && session.identityRequired ? PlayerIdentity.recreationMessage()
                : "Cette commande est indisponible pendant le coma, le wipe ou sous entrave.");
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!plugin.getConfig().getBoolean("player.coma-enabled", false)) {
            sender.sendMessage("Le module Coma est désactivé sur ce serveur.");
            return true;
        }
        if (command.getName().equals("coma")) {
            if (sender instanceof Player player) return comaCommand(player, arguments);
            else sender.sendMessage("État disponible en jeu avec /coma.");
            return true;
        }
        if (arguments.length > 0 && arguments[0].equalsIgnoreCase("wipe")) return wipes.staff(sender, arguments);
        if (arguments.length != 2 || !arguments[0].equalsIgnoreCase("revive")) return false;
        if (!sender.hasPermission("wayrift.player.admin.revive")) {
            sender.sendMessage("Tu n’as pas la permission de réanimer en tant que GM.");
            return true;
        }
        Player target = findPlayer(arguments[1]);
        Session session = target == null ? null : sessions.get(target.getUniqueId());
        if (session == null || session.phase != Phase.DOWN) {
            sender.sendMessage("Aucun joueur connecté en coma disponible pour cette réanimation.");
            return true;
        }
        settle(target, session, Mode.GM, null, 0, sender);
        return true;
    }

    private boolean comaCommand(Player player, String[] arguments) {
        var session = sessions.get(player.getUniqueId());
        if (arguments.length == 0) status(player, session);
        else if (arguments.length == 3 && (arguments[0].equals("accord") || arguments[0].equals("refus"))) {
            try { rackets.answer(player, UUID.fromString(arguments[1]), UUID.fromString(arguments[2]), arguments[0].equals("accord")); }
            catch (IllegalArgumentException invalid) { player.sendMessage("Réponse à l’inspection invalide."); }
        } else if (arguments.length == 4 && arguments[0].equals("prendre-vivant")) {
            try { rackets.take(player, UUID.fromString(arguments[1]), Integer.parseInt(arguments[2]), arguments[3]); }
            catch (IllegalArgumentException invalid) { player.sendMessage("Prélèvement invalide."); }
        }
        else if (arguments.length == 4 && arguments[0].equals("prendre") && session != null && canLoot(player, session.characterId)) {
            try { bodies.take(player, session.characterId, UUID.fromString(arguments[1]), Integer.parseInt(arguments[2]), arguments[3]); }
            catch (IllegalArgumentException invalid) { player.sendMessage("Prélèvement invalide."); }
        }
        else if (arguments.length == 1 && arguments[0].equalsIgnoreCase("accepter")) acceptAid(player, session);
        else if ((arguments.length == 1 || arguments.length == 2 && arguments[1].equalsIgnoreCase("confirmer"))
                && arguments[0].equalsIgnoreCase("auto")) automatic(player, session, arguments.length == 2);
        else player.sendMessage("Pour soigner, accroupis-toi et fais un clic droit sur le joueur Down ou son corps.");
        return true;
    }

    private void automatic(Player player, Session session, boolean confirm) {
        if (session == null || session.phase != Phase.DOWN) { status(player, session); return; }
        var tariff = ReviveTariff.automatic(session.coma.startedAt(), clock.instant(), zone);
        if (tariff.isEmpty()) {
            long delay = java.time.ZonedDateTime.ofInstant(session.coma.startedAt(), zone).getHour();
            long remaining = (delay >= 5 && delay < 20 ? 900 : 3600)
                    - Math.max(0, Duration.between(session.coma.startedAt(), clock.instant()).toSeconds());
            player.sendMessage("Réanimation automatique disponible dans " + Math.max(1, remaining) + " s.");
            return;
        }
        if (!confirm || !session.automaticQuoted) {
            session.automaticQuoted = true;
            String action = hub.contains(player.getLocation()) ? "Se réanimer et retourner en RP" : "Se réanimer sur place";
            player.sendMessage(OfflineBodies.choice("[" + action + " — jusqu’à " + tariff.getAsInt() + "¢]",
                    "/wayrift:coma auto confirmer"));
            return;
        }
        if (requests.containsKey(player.getUniqueId())) {
            player.sendMessage("Une demande de soins est déjà en cours.");
            return;
        }
        session.automaticQuoted = false;
        settle(player, session, Mode.AUTOMATIC, null, tariff.getAsInt(), player);
    }

    private void beginAid(Player healer, Player target) {
        if (target == null || healer.equals(target)) { healer.sendMessage("Choisis un autre joueur connecté en coma."); return; }
        var patient = sessions.get(target.getUniqueId());
        var helper = sessions.get(healer.getUniqueId());
        if (patient == null || patient.phase != Phase.DOWN || patient.racketTransfer != null || helper == null || helper.characterId == null
                || !canLoot(healer, helper.characterId) || !nearDown(healer, target)) {
            healer.sendMessage("Approche-toi d’un joueur en coma avec ton personnage actif.");
            return;
        }
        if (requests.containsKey(target.getUniqueId())
                || requests.values().stream().anyMatch(aid -> aid.healerAccount.equals(healer.getUniqueId()))) {
            healer.sendMessage("Une demande de soins est déjà en cours.");
            return;
        }
        Aid request = new Aid(healer.getUniqueId(), helper.characterId);
        requests.put(target.getUniqueId(), request);
        healer.sendMessage("Reste accroupi près du joueur pendant 15 secondes.");
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (requests.get(target.getUniqueId()) != request) { task.cancel(); return; }
            if (!current(target, patient) || !current(healer, helper) || patient.phase != Phase.DOWN
                    || !canLoot(healer, helper.characterId) || !nearDown(healer, target)
                    || (request.expiresAt == null && !healer.isSneaking())) {
                requests.remove(target.getUniqueId());
                if (healer.isOnline()) healer.sendMessage("Soins interrompus.");
                task.cancel();
                return;
            }
            if (request.expiresAt == null && ++request.ticks >= 300) {
                request.expiresAt = clock.instant().plusSeconds(requestSeconds);
                target.sendMessage(OfflineBodies.choice("[Accepter les soins proposés — jusqu’à 250¢]", "/wayrift:coma accepter"));
            } else if (request.expiresAt != null && !clock.instant().isBefore(request.expiresAt)) {
                requests.remove(target.getUniqueId());
                task.cancel();
            }
        }, 1, 1);
    }

    private void acceptAid(Player patient, Session session) {
        Aid request = requests.get(patient.getUniqueId());
        Player healer = request == null ? null : plugin.getServer().getPlayer(request.healerAccount);
        if (session == null || session.phase != Phase.DOWN || request == null || request.expiresAt == null
                || !clock.instant().isBefore(request.expiresAt) || healer == null || restricted(healer) || !nearDown(healer, patient)) {
            patient.sendMessage("Aucune proposition de soins valide à accepter.");
            return;
        }
        settle(patient, session, Mode.COLLEAGUE, request.healerCharacter, 250, patient);
    }

    boolean nearDown(Player first, Player second) {
        if (hub.contains(second.getLocation())) return bodies.reachableLive(first, second);
        return first.getWorld().equals(second.getWorld()) && first.getLocation().distanceSquared(second.getLocation()) <= 4;
    }

    private void offlineAid(Player healer, Session helper, OfflineBodies.Body body) {
        if (!bodies.reachable(healer, body) || requests.containsKey(body.account())
                || requests.values().stream().anyMatch(aid -> aid.healerAccount.equals(healer.getUniqueId()))) return;
        Aid request = new Aid(healer.getUniqueId(), helper.characterId);
        requests.put(body.account(), request);
        healer.sendMessage("Reste accroupi près du corps pendant 15 secondes.");
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (requests.get(body.account()) != request) { task.cancel(); return; }
            if (!current(healer, helper) || !canLoot(healer, helper.characterId)
                    || !healer.isSneaking() || !bodies.reachable(healer, body)) {
                requests.remove(body.account());
                task.cancel();
                return;
            }
            if (++request.ticks < 300) return;
            task.cancel();
            identity.query(() -> repository.revive(body.coma(), Mode.COLLEAGUE, helper.characterId, 250, clock.instant()))
                    .whenComplete((payment, error) -> plugin.onMain(() -> {
                        requests.remove(body.account(), request);
                        if (error == null && payment.isPresent()) {
                            bodies.remove(body.account());
                            if (healer.isOnline()) healer.sendMessage("Soins enregistrés. Le joueur se réveillera à sa reconnexion.");
                        } else if (healer.isOnline()) {
                            healer.sendMessage(error instanceof IllegalStateException ? error.getMessage()
                                    : error == null ? "Ce corps n’est plus disponible." : PlayerIdentity.UNAVAILABLE);
                        }
                    }));
        }, 1, 1);
    }

    private void settle(Player target, Session session, Mode mode, UUID healer, int tariff, CommandSender requester) {
        if (session.racketTransfer != null) {
            requester.sendMessage("Un prélèvement est en cours. Réessaie dans un instant.");
            return;
        }
        Coma coma = session.coma;
        session.phase = Phase.REVIVING;
        requests.remove(target.getUniqueId());
        identity.query(() -> repository.revive(coma, mode, healer, tariff, clock.instant()))
                .whenComplete((payment, error) -> plugin.onMain(() -> {
                    if (error instanceof IllegalStateException) {
                        if (current(target, session)) session.phase = Phase.DOWN;
                        requester.sendMessage(error.getMessage());
                        return;
                    }
                    if (error != null || payment.isEmpty()) {
                        if (current(target, session)) fail(target, session);
                        return;
                    }
                    if (current(target, session)) {
                        if (mode != Mode.GM) target.sendMessage("Soins enregistrés : " + payment.orElseThrow().debited() + "¢ prélevés.");
                        deliver(target, session, mode);
                    }
                    if (requester != target) requester.sendMessage("Réanimation GM enregistrée.");
                }));
    }

    private Player findPlayer(String argument) {
        try { return plugin.getServer().getPlayer(UUID.fromString(argument)); }
        catch (IllegalArgumentException error) { return plugin.getServer().getPlayerExact(argument); }
    }

    private void deliver(Player player, Session session, Mode mode) {
        session.phase = Phase.REVIVING;
        try {
            hub.leave(player);
            bodies.remove(player.getUniqueId());
            var maximum = player.getAttribute(Attribute.MAX_HEALTH);
            player.setHealth(Math.min(10, maximum == null ? 20 : maximum.getValue()));
            if (mode == Mode.COLLEAGUE) {
                player.removePotionEffect(PotionEffectType.WEAKNESS);
                player.removePotionEffect(PotionEffectType.SLOWNESS);
                player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 15 * 60 * 20, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 15 * 60 * 20, 0));
            }
            player.saveData();
        } catch (RuntimeException error) {
            fail(player, session);
            return;
        }
        Coma coma = session.coma;
        identity.query(() -> repository.delivered(coma)).whenComplete((changed, error) -> plugin.onMain(() -> {
            if (!current(player, session)) return;
            if (error != null || !changed) fail(player, session);
            else {
                session.coma = null;
                session.phase = Phase.HEALTHY;
                bodies.collect(player, session.characterId);
                player.sendMessage("Tu as été réanimé sur place.");
            }
        }));
    }

    private void enteredComa(Player player, Session session) {
        try {
            hub.enter(player);
            if (session.showHubBody && hub.contains(player.getLocation())) {
                var origin = hub.origin(player);
                if (origin != null) bodies.showLive(player, session.coma, origin);
            }
        } catch (RuntimeException error) { fail(player, session); return; }
        session.phase = Phase.DOWN;
        status(player, session);
        if (hub.contains(player.getLocation())) player.sendMessage(OfflineBodies.choice("[Ouvrir mon compte WayRift]", "/wayrift:hubcompte"));
        wipes.announce(player, session.coma);
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (!current(player, session) || session.phase != Phase.DOWN) { task.cancel(); return; }
            if (ReviveTariff.automatic(session.coma.startedAt(), clock.instant(), zone).isPresent()) {
                automatic(player, session, false);
                task.cancel();
            }
        }, 1, 20);
    }

    private void status(Player player, Session session) {
        if (session != null && session.phase == Phase.DOWN) {
            long seconds = Math.max(0, Duration.between(session.coma.startedAt(), clock.instant()).toSeconds());
            player.sendMessage("Coma depuis " + seconds / 60 + " min " + seconds % 60 + " s. Le choix de réanimation apparaîtra après le délai.");
        } else if (session != null && session.phase == Phase.HEALTHY) player.sendMessage("Tu n’es pas dans le coma.");
        else player.sendMessage("État du personnage en cours de chargement ou indisponible.");
    }

    private boolean locked(Player player) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && (session.phase != Phase.HEALTHY || session.racketTransfer != null);
    }

    private boolean restricted(Player player) {
        Session session = sessions.get(player.getUniqueId());
        return locked(player) || prisoners.detained(player) || session != null && session.identityRequired;
    }

    private boolean current(Player player, Session session) {
        return player.isOnline() && sessions.get(player.getUniqueId()) == session;
    }

    private void fail(Player player, Session session) {
        session.phase = Phase.UNAVAILABLE;
        plugin.getLogger().warning("Transition de coma indisponible. Vérifier le stockage et l’état du joueur avant reprise.");
        player.sendMessage(PlayerIdentity.UNAVAILABLE);
    }

    boolean canLoot(Player player, UUID character) {
        return character != null && character.equals(racketCharacter(player, false)) && !restricted(player);
    }

    UUID racketCharacter(Player player, boolean down) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && session.racketTransfer == null && session.phase == (down ? Phase.DOWN : Phase.HEALTHY)
                ? session.characterId : null;
    }

    Coma downEpisode(Player player) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && session.phase == Phase.DOWN ? session.coma : null;
    }

    boolean beginInventoryTransfer(Player target, UUID character, boolean down, UUID transfer) {
        if (!character.equals(racketCharacter(target, down))) return false;
        sessions.get(target.getUniqueId()).racketTransfer = transfer;
        return true;
    }

    boolean inventoryTransferInProgress(Player target, UUID transfer) {
        Session session = sessions.get(target.getUniqueId());
        return session != null && transfer.equals(session.racketTransfer);
    }

    void endInventoryTransfer(Player target, UUID transfer) {
        if (inventoryTransferInProgress(target, transfer)) sessions.get(target.getUniqueId()).racketTransfer = null;
    }

    boolean pendingInventoryTransfer(UUID character) throws java.sql.SQLException { return bodies.recovery(character) != null; }

    void close() { bodies.close(); prisoners.close(); }

    PlayerWipes wipes() { return wipes; }

    UUID wipeCharacter(Player player) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && session.racketTransfer == null && (session.phase == Phase.HEALTHY || session.phase == Phase.DOWN)
                ? session.characterId : null;
    }

    Coma wipeEpisode(Player player) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && session.phase == Phase.DOWN ? session.coma : null;
    }

    boolean lockForWipe(Player player, UUID character) {
        if (!character.equals(wipeCharacter(player))) return false;
        Session session = sessions.get(player.getUniqueId());
        session.phaseBeforeWipe = session.phase;
        session.phase = Phase.WIPING;
        requests.remove(player.getUniqueId());
        requests.values().removeIf(request -> request.healerAccount.equals(player.getUniqueId()));
        rackets.quit(player);
        return true;
    }

    void identityWiped(Player player, UUID character) {
        Session session = sessions.get(player.getUniqueId());
        if (session == null || !wipeLocked(player, character) || session.phaseBeforeWipe == null) {
            reload(player);
            return;
        }
        session.identityRequired = true;
        session.phaseBeforeWipe = null;
        player.sendMessage(PlayerIdentity.recreationMessage());
        resume(player, session);
    }

    boolean wipeLocked(Player player, UUID character) {
        Session session = sessions.get(player.getUniqueId());
        return session != null && session.phase == Phase.WIPING && character.equals(session.characterId);
    }

    void rejectWipe(Player player) {
        Session session = sessions.get(player.getUniqueId());
        if (session != null && player.isOnline() && session.phase == Phase.WIPING) resume(player, session);
    }

    private record Loaded(UUID characterId, Coma coma, List<Slot> inventory, Recovery recovery,
                          List<Restraint> restraints, Job wipe, InventoryWipe lastInventory, boolean identityRequired) {}

    private static final class Aid {
        private final UUID healerAccount;
        private final UUID healerCharacter;
        private int ticks;
        private Instant expiresAt;

        private Aid(UUID healerAccount, UUID healerCharacter) {
            this.healerAccount = healerAccount;
            this.healerCharacter = healerCharacter;
        }
    }
}
