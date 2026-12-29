package fr.wayrift.paper;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.*;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import static org.junit.jupiter.api.Assertions.*;

class PluginSmokeIT {
    private ServerMock server;
    private JavaPlugin plugin;
    private Object api;
    private int fixtureNames;

    @BeforeEach void start() throws Exception { boot(1); }
    @AfterEach void stop() { MockBukkit.unmock(); }

    private void boot(int season) throws Exception {
        boot(season, false);
    }

    private void boot(int season, boolean comaEnabled) throws Exception { boot(season, comaEnabled, false); }

    private void boot(int season, boolean comaEnabled, boolean gmEnabled) throws Exception {
        boot(season, comaEnabled, gmEnabled, false);
    }

    private void boot(int season, boolean comaEnabled, boolean gmEnabled, boolean hubEnabled) throws Exception {
        boot(season, comaEnabled, gmEnabled, hubEnabled, false);
    }

    private void boot(int season, boolean comaEnabled, boolean gmEnabled, boolean hubEnabled, boolean miningEnabled) throws Exception {
        fixtureNames = 0;
        server = MockBukkit.mock();
        if (hubEnabled || miningEnabled) server.addSimpleWorld("wayrift_rp");
        if (hubEnabled) server.addSimpleWorld("wayrift_hub");
        if (miningEnabled) server.addSimpleWorld("wayrift_mine");
        plugin = (JavaPlugin) MockBukkit.loadJar(System.getProperty("wayrift.test.jar"));
        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(
                plugin.getResource("config.yml"), java.nio.charset.StandardCharsets.UTF_8));
        configuration.set("storage.mode", "h2");
        configuration.set("identity.oath", "Je respecte les règles RP de WayRift.");
        configuration.set("player.coma-enabled", comaEnabled);
        configuration.set("player.gm-events-enabled", gmEnabled);
        if (miningEnabled) {
            var now = java.time.LocalTime.now(java.time.Clock.systemUTC()).withSecond(0).withNano(0);
            configuration.set("worlds.timezone", "UTC");
            configuration.set("worlds.mining-world", "wayrift_mine");
            configuration.set("worlds.player-world", "wayrift_rp");
            configuration.set("worlds.mining-open-start", now.plusHours(1).toString());
            configuration.set("worlds.mining-open-end", now.plusHours(2).toString());
        }
        if (hubEnabled) {
            configuration.set("player.hub-world", "wayrift_hub");
            configuration.set("skin-draw.catalogue.eclaireur.label", "Éclaireur");
            configuration.set("skin-draw.catalogue.eclaireur.rarity", "EPIC");
            configuration.set("skin-draw.key-sources.test", 2);
        }
        configuration.set("groups.season", season);
        assertTrue(plugin.getDataFolder().isDirectory() || plugin.getDataFolder().mkdirs());
        configuration.save(new java.io.File(plugin.getDataFolder(), "config.yml"));
        plugin.reloadConfig();
        plugin.getDescription().getPermissions().stream()
                .filter(permission -> server.getPluginManager().getPermission(permission.getName()) == null)
                .forEach(permission -> server.getPluginManager().addPermission(permission));
        server.getPluginManager().enablePlugin(plugin);
        assertTrue(plugin.isEnabled());
        Class<?> apiType = plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.GroupsApi");
        api = server.getServicesManager().load(apiType);
        assertNotNull(api);
        await(() -> (boolean) call(api, "ready", new Class<?>[0]));
    }

    private static Object call(Object target, String name, Class<?>[] types, Object... arguments) {
        try { return target.getClass().getMethod(name, types).invoke(target, arguments); }
        catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    private List<?> memberships(UUID player) {
        return (List<?>) call(api, "memberships", new Class<?>[]{UUID.class}, player);
    }

    private void await(java.util.function.BooleanSupplier condition) {
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            while (!condition.getAsBoolean()) Thread.sleep(5);
        });
        server.getScheduler().performOneTick();
    }

    private PlayerMock player(String name) {
        PlayerMock player = server.addPlayer(name);
        assertTrue(player.hasPermission("wayrift.groups.use"));
        if (!plugin.getConfig().getBoolean("player.coma-enabled")) {
            try { createCharacterForComa(player, "Fixture " + String.valueOf((char) ('A' + fixtureNames++)).repeat(4)); }
            catch (Exception error) { throw new IllegalStateException("Inscription du joueur de test impossible.", error); }
        }
        return player;
    }
    private void create(PlayerMock player, String name) {
        int expected = memberships(player.getUniqueId()).size() + 1;
        assertTrue(server.dispatchCommand(player, "creategroupe " + name));
        await(() -> memberships(player.getUniqueId()).size() == expected);
    }

    @Test void packagedPluginLoadsHelpAliasesAndCreatesGroup() {
        PlayerMock chief = player("Chef");
        assertTrue(server.dispatchCommand(chief, "f help"));
        assertTrue(chief.nextMessage().contains("aide"));
        create(chief, "Aube");
        assertEquals("Aube", call(memberships(chief.getUniqueId()).getFirst(), "name", new Class<?>[0]));
        assertTrue(server.dispatchCommand(chief, "groupe info"));
    }

    @Test void nearbyPaymentUsesPrivateChatAndOneConfirmation() throws Exception {
        PlayerMock payer = player("Payeur");
        PlayerMock recipient = player("Client");
        UUID character = (UUID) call(activeForWipe(payer).orElseThrow(), "characterId", new Class<?>[0]);
        var driver = (java.sql.Driver) plugin.getClass().getClassLoader().loadClass("org.h2.Driver").getConstructor().newInstance();
        var properties = new java.util.Properties();
        properties.setProperty("user", "sa");
        String database = plugin.getDataFolder().toPath().toAbsolutePath().resolve("groups").toString().replace('\\', '/');
        try (var connection = driver.connect("jdbc:h2:file:" + database + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE", properties);
             var insert = connection.prepareStatement("INSERT INTO wayrift_obol_balance (owner_id, balance) VALUES (?, 100)")) {
            insert.setString(1, character.toString());
            insert.executeUpdate();
        }
        assertTrue(payer.teleport(recipient.getLocation()));
        payer.simulateSneak(true);
        rightClick(payer, recipient);
        awaitMessage(payer, "Saisis le montant");
        privateChat(payer, "40");
        String action = nextChatClick(payer, "oboles confirmer");
        server.dispatchCommand(payer, action.substring(1));
        awaitMessage(payer, "Paiement enregistré : 40¢");
        awaitMessage(recipient, "reçu 40¢");
        server.dispatchCommand(payer, action.substring(1));
        awaitMessage(payer, "proposition n’est plus valide");
        server.dispatchCommand(payer, "oboles");
        awaitMessage(payer, "Ton solde : 60¢");
        server.dispatchCommand(recipient, "oboles");
        awaitMessage(recipient, "Ton solde : 40¢");
    }

    @Test void characterRequiresPermissionAndExplicitOathConfirmation() throws Exception {
        PlayerMock player = server.addPlayer("Identite");
        awaitMessage(player, "Quel est le prénom");
        server.dispatchCommand(player, "f help");
        awaitMessage(player, "Termine ton inscription");
        var permission = player.addAttachment(plugin, "wayrift.identity.create", false);
        privateChat(player, "Alba");
        awaitMessage(player, "permission");
        player.removeAttachment(permission);
        String confirmation = submitNames(player, "Alba", "Mercier");
        assertTrue(activeForWipe(player).isEmpty());
        privateChat(player, "J’accepte");
        assertTrue(activeForWipe(player).isEmpty());
        server.dispatchCommand(player, confirmation.substring(1));
        awaitMessage(player, "Personnage créé : Alba Mercier");
        var saved = activeForWipe(player).orElseThrow();
        assertEquals("Alba", call(saved, "givenName", new Class<?>[0]));
        assertEquals("Mercier", call(saved, "familyName", new Class<?>[0]));
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(player, net.kyori.adventure.text.Component.empty()));
        for (int attempt = 0; attempt < 20; attempt++) {
            server.getScheduler().performOneTick();
            Thread.sleep(5);
        }
        server.dispatchCommand(player, "f help");
        awaitMessage(player, "aide");
        assertEquals(saved, activeForWipe(player).orElseThrow());
    }

    @Test void existingUnsplitIdentityPassesWithoutOnboarding() throws Exception {
        PlayerMock existing = new PlayerMock(server, "Ancien");
        var loader = plugin.getClass().getClassLoader();
        Class<?> sourceType = loader.loadClass("org.h2.jdbcx.JdbcDataSource");
        Object source = sourceType.getConstructor().newInstance();
        String database = plugin.getDataFolder().toPath().toAbsolutePath().resolve("groups").toString().replace('\\', '/');
        sourceType.getMethod("setURL", String.class).invoke(source, "jdbc:h2:file:" + database + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE");
        sourceType.getMethod("setUser", String.class).invoke(source, "sa");
        Class<?> repositoryType = loader.loadClass("fr.wayrift.identity.SqlIdentityRepository");
        Object repository = repositoryType.getConstructor(javax.sql.DataSource.class).newInstance(source);
        Object legacy = repositoryType.getMethod("create", UUID.class, String.class, java.time.Instant.class)
                .invoke(repository, existing.getUniqueId(), "Alba Mercier", java.time.Instant.now());
        server.addPlayer(existing);
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        boolean registered = false;
        while (!registered && System.nanoTime() < deadline) {
            server.getScheduler().performOneTick();
            var command = new org.bukkit.event.player.PlayerCommandPreprocessEvent(existing, "/f help");
            server.getPluginManager().callEvent(command);
            registered = !command.isCancelled();
            if (!registered) Thread.sleep(5);
        }
        assertTrue(registered);
        var identity = activeForWipe(existing).orElseThrow();
        assertEquals(legacy, identity);
        assertNull(call(identity, "givenName", new Class<?>[0]));
        assertNull(call(identity, "familyName", new Class<?>[0]));
    }

    @Test void miningWorldRefusesEarlyEntryAndEvacuatesAPlayerOnJoin() throws Exception {
        stop();
        boot(1, false, false, false, true);
        var player = player("Mineur");
        var rp = server.getWorld("wayrift_rp");
        var mine = server.getWorld("wayrift_mine");
        var point = new org.bukkit.Location(rp, 3.5, 65, 3.5);
        rp.getBlockAt(3, 64, 3).setType(org.bukkit.Material.STONE);
        assertTrue(player.teleport(point));
        player.addAttachment(plugin, "wayrift.world.admin.returns", true);
        assertTrue(server.dispatchCommand(player, "wm retours ajouter accueil"));
        awaitMessage(player, "Point de retour ajouté");
        assertFalse(player.teleport(mine.getSpawnLocation()));
        awaitMessage(player, "Le monde minier est fermé");
        // Simulate the saved location of someone who disconnected before closing.
        player.setLocation(mine.getSpawnLocation());
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(player, net.kyori.adventure.text.Component.empty()));
        awaitMessage(player, "Tu as été ramené dans le monde joueur");
        assertEquals(point, player.getLocation());
        assertTrue(activeForWipe(player).isPresent());
        server.getScheduler().performOneTick();
        player.addAttachment(plugin, "wayrift.world.admin.day0", true);
        assertTrue(player.hasPermission("wayrift.world.admin.day0"));
        assertTrue(server.dispatchCommand(player, "wm day0 activate"));
        String confirmation = player.nextMessage();
        assertTrue(confirmation != null && confirmation.contains("Mine ouverte en continu"), () -> "Réponse Jour 0 : " + confirmation);
        assertTrue(plugin.getConfig().getLong("worlds.mining-day0-until") > 0);
        var saved = YamlConfiguration.loadConfiguration(new java.io.File(plugin.getDataFolder(), "config.yml"));
        assertEquals(plugin.getConfig().getLong("worlds.mining-day0-until"), saved.getLong("worlds.mining-day0-until"));
        assertTrue(player.teleport(mine.getSpawnLocation()));
        plugin.getConfig().set("worlds.mining-day0-until", 1L);
        server.getScheduler().performTicks(20);
        awaitMessage(player, "Tu as été ramené dans le monde joueur");
        assertEquals(point, player.getLocation());
    }

    @Test void comaHubAllowsWalkingButRequiresReviveToReturn() throws Exception {
        stop();
        boot(1, true, false, true);
        var rp = server.getWorld("wayrift_rp");
        var player = new PlayerMock(server, "Voyageur") {
            @Override public void saveData() {}
        };
        server.addPlayer(player);
        createCharacterForComa(player, "Alba Mercier");
        var origin = new org.bukkit.Location(rp, 17.5, 65, 20.5, 37, 12);
        assertTrue(player.teleport(origin));
        server.getPluginManager().callEvent(new org.bukkit.event.entity.EntityDamageEvent(player,
                org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL, 100));
        awaitMessage(player, "Coma depuis");
        assertEquals("wayrift_hub", player.getWorld().getName());
        var account = new org.bukkit.event.player.PlayerCommandPreprocessEvent(player, "/wayrift:hubcompte");
        server.getPluginManager().callEvent(account);
        assertFalse(account.isCancelled());
        server.dispatchCommand(player, "hubcompte");
        awaitMessage(player, "Ton compte WayRift");
        server.dispatchCommand(player, "hubcompte prestige");
        awaitMessage(player, "disponible à partir de la V3");
        server.dispatchCommand(player, "hubcompte heritage");
        awaitMessage(player, "Aucun héritage de groupe");
        server.dispatchCommand(player, "hubcompte skins");
        awaitMessage(player, "garde-robe WayRift n’est pas encore raccordée");
        registerTestWardrobe(player);
        server.dispatchCommand(player, "hubcompte skins");
        awaitMessage(player, "Équiper Aventurier");
        server.dispatchCommand(player, "hubcompte equiper inconnu");
        awaitMessage(player, "n’est plus disponible pour ton compte");
        server.dispatchCommand(player, "hubcompte equiper aventurier");
        awaitMessage(player, "Skin équipé");
        server.dispatchCommand(server.getConsoleSender(), "cle-skin test " + player.getUniqueId());
        server.dispatchCommand(player, "hubcompte tirage");
        String draw = nextChatClick(player, "hubcompte tirer");
        server.dispatchCommand(player, draw.substring(1));
        awaitMessage(player, "Skin obtenu : Éclaireur");
        server.dispatchCommand(player, draw.substring(1));
        awaitMessage(player, "Ce tirage a expiré");
        server.dispatchCommand(player, "hubcompte tirage");
        awaitMessage(player, "Clés de skin : 1");
        server.dispatchCommand(player, "hubcompte skins");
        nextChatClick(player, "hubcompte collection eclaireur");
        var to = player.getLocation().add(1, 0, 0);
        var move = new org.bukkit.event.player.PlayerMoveEvent(player, player.getLocation(), to);
        server.getPluginManager().callEvent(move);
        assertEquals(to, move.getTo());
        assertFalse(player.teleport(origin));
        server.dispatchCommand(player, "coma auto confirmer");
        awaitMessage(player, "Réanimation automatique disponible dans");
        assertEquals("wayrift_hub", player.getWorld().getName());
        var driver = (java.sql.Driver) plugin.getClass().getClassLoader().loadClass("org.h2.Driver").getConstructor().newInstance();
        var properties = new java.util.Properties();
        properties.setProperty("user", "sa");
        String database = plugin.getDataFolder().toPath().toAbsolutePath().resolve("groups").toString().replace('\\', '/');
        try (var connection = driver.connect("jdbc:h2:file:" + database + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE", properties);
             var update = connection.prepareStatement("UPDATE wayrift_coma SET started_at = ?")) {
            update.setLong(1, java.time.Instant.now().minus(Duration.ofHours(2)).toEpochMilli());
            assertEquals(1, update.executeUpdate());
        }
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(player, net.kyori.adventure.text.Component.empty()));
        awaitMessage(player, "retourner en RP");
        server.dispatchCommand(player, "coma auto confirmer");
        awaitMessage(player, "réanimé sur place");
        assertEquals(origin, player.getLocation());
        assertEquals(10, player.getHealth());
        server.dispatchCommand(player, "hubcompte");
        awaitMessage(player, "accessible depuis le hub");
    }

    private <T> void registerTestWardrobe(Player player) throws Exception {
        var loader = plugin.getClass().getClassLoader();
        @SuppressWarnings("unchecked")
        Class<T> service = (Class<T>) loader.loadClass("fr.wayrift.paper.api.SkinWardrobe");
        Object skin = loader.loadClass(service.getName() + "$Skin")
                .getConstructor(String.class, String.class, boolean.class)
                .newInstance("aventurier", "Aventurier", false);
        Object adapter = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[]{ service }, (proxy, method, args) ->
                switch (method.getName()) {
                    case "available" -> player.getUniqueId().equals(args[0]) ? List.of(skin) : List.of();
                    case "equip" -> player.equals(args[0]) && "aventurier".equals(args[1]);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        server.getServicesManager().register(service, service.cast(adapter), plugin, org.bukkit.plugin.ServicePriority.Normal);
    }

    @Test void hubReadsThePersistentCharacterStateAndGmEventsAreOffByDefault() throws Exception {
        stop();
        boot(1, true);
        PlayerMock player = player("Voyageur");
        player.addAttachment(plugin, "wayrift.player.admin.gmblock", true);
        Class<?> api = plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.HubStatus");
        Object hub = server.getServicesManager().load(api);
        Method status = api.getMethod("status", UUID.class);
        var timeout = java.util.concurrent.TimeUnit.SECONDS;
        assertEquals("IDENTITY_REQUIRED", ((CompletableFuture<?>) status.invoke(hub, player.getUniqueId())).get(5, timeout).toString());
        createCharacterForComa(player, "Alba Mercier");
        assertEquals("PLAYABLE", ((CompletableFuture<?>) status.invoke(hub, player.getUniqueId())).get(5, timeout).toString());
        server.dispatchCommand(player, "gmevent rejoindre test");
        awaitMessage(player, "événements GM sont désactivés");
        var damage = new org.bukkit.event.entity.EntityDamageEvent(player,
                org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL, 100);
        server.getPluginManager().callEvent(damage);
        awaitMessage(player, "Coma depuis");
        assertEquals("DOWN", ((CompletableFuture<?>) status.invoke(hub, player.getUniqueId())).get(5, timeout).toString());
    }

    @Test void lethalDamageAndColleagueReviveUseComaAndGmRules() throws Exception {
        stop();
        boot(1, true, true);
        PlayerMock player = new PlayerMock(server, "Coma") {
            @Override public void saveData() {}
        };
        server.addPlayer(player);
        createCharacterForComa(player, "Alba Mercier");
        PlayerMock healer = player("Soigneur");
        createCharacterForComa(healer, "Tobias Leroy");
        Class<?> apiType = plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.IdentityApi");
        Object identityApi = server.getServicesManager().load(apiType);
        Method active = apiType.getMethod("activeCharacter", UUID.class);
        var damage = new org.bukkit.event.entity.EntityDamageEvent(player,
                org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL, 100);
        server.getPluginManager().callEvent(damage);
        assertTrue(damage.isCancelled());
        ((CompletableFuture<?>) active.invoke(identityApi, player.getUniqueId())).get(5, java.util.concurrent.TimeUnit.SECONDS);
        awaitMessage(player, "Coma depuis");
        var from = player.getLocation();
        var move = new org.bukkit.event.player.PlayerMoveEvent(player, from, from.clone().add(1, 0, 0));
        server.getPluginManager().callEvent(move);
        assertEquals(from.getX(), move.getTo().getX());
        var message = new org.bukkit.event.player.PlayerCommandPreprocessEvent(player, "/msg Destinataire aide");
        server.getPluginManager().callEvent(message);
        assertFalse(message.isCancelled());
        var shortcut = new org.bukkit.event.player.PlayerCommandPreprocessEvent(player, "/home");
        server.getPluginManager().callEvent(shortcut);
        assertTrue(shortcut.isCancelled());
        assertFalse(player.hasPermission("wayrift.player.admin.revive"));
        assertTrue(player.isOnline());
        while (player.nextMessage() != null) {}
        server.dispatchCommand(player, "coma auto");
        assertTrue(player.nextMessage().contains("disponible dans"));

        assertTrue(healer.teleport(player.getLocation()));
        healer.addAttachment(plugin, "wayrift.player.admin.gmblock", true);
        server.dispatchCommand(healer, "gmevent rejoindre test");
        awaitMessage(healer, "Événement GM mis à jour");
        server.dispatchCommand(healer, "gmevent bloquer test Coma 5");
        awaitMessage(healer, "Événement GM mis à jour");
        healer.simulateSneak(true);
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerInteractEntityEvent(healer, player,
                org.bukkit.inventory.EquipmentSlot.HAND));
        server.getScheduler().performTicks(300);
        awaitMessage(player, "soins proposés");
        server.dispatchCommand(player, "coma accepter");
        awaitMessage(player, "bloquée par un événement GM");
        server.dispatchCommand(healer, "gmevent liberer test tous");
        awaitMessage(healer, "Événement GM mis à jour");
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerInteractEntityEvent(healer, player,
                org.bukkit.inventory.EquipmentSlot.HAND));
        server.getScheduler().performTicks(300);
        awaitMessage(player, "soins proposés");
        server.dispatchCommand(player, "coma accepter");
        awaitMessage(player, "été réanimé");
        assertEquals(10, player.getHealth());
        assertEquals(1, player.getPotionEffect(org.bukkit.potion.PotionEffectType.WEAKNESS).getAmplifier());
        assertEquals(0, player.getPotionEffect(org.bukkit.potion.PotionEffectType.SLOWNESS).getAmplifier());
    }

    private void createCharacterForComa(PlayerMock player, String name) throws Exception {
        awaitMessage(player, "Quel est le prénom");
        String[] parts = name.split(" ", 2);
        String confirmation = submitNames(player, parts[0], parts[1]);
        server.dispatchCommand(player, confirmation.substring(1));
        awaitMessage(player, "Personnage créé");
    }

    private String submitNames(PlayerMock player, String given, String family) throws Exception {
        privateChat(player, given);
        awaitMessage(player, "nom de famille RP");
        privateChat(player, family);
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            server.getScheduler().performOneTick();
            net.kyori.adventure.text.Component message;
            while ((message = player.nextComponentMessage()) != null) {
                for (var child : message.children()) {
                    if (child.clickEvent() != null && clickCommand(child).contains("personnage confirmer")) return clickCommand(child);
                }
                if (message.clickEvent() != null && clickCommand(message).contains("personnage confirmer")) return clickCommand(message);
            }
            Thread.sleep(5);
        }
        return fail("Clic d'acceptation du serment attendu.");
    }

    private void privateChat(PlayerMock player, String input) throws Exception {
        var message = net.kyori.adventure.text.Component.text(input);
        var event = new io.papermc.paper.event.player.AsyncChatEvent(true, player, java.util.Set.of(),
                io.papermc.paper.chat.ChatRenderer.defaultRenderer(), message, message,
                net.kyori.adventure.chat.SignedMessage.system(input, message));
        CompletableFuture.runAsync(() -> server.getPluginManager().callEvent(event)).get(5, java.util.concurrent.TimeUnit.SECONDS);
        assertTrue(event.isCancelled(), "Une réponse à l’inscription ne doit pas être publiée.");
    }

    @Test void inspectionUsesPhysicalConditionsAndTargetConsentThroughChatClicks() throws Exception {
        stop();
        boot(1, true);
        PlayerMock target = player("Cible");
        createCharacterForComa(target, "Émile Rivière");
        PlayerMock inspector = player("Inspecteur");
        createCharacterForComa(inspector, "Tobias Leroy");
        var targetLocation = target.getLocation();
        targetLocation.setYaw(0);
        targetLocation.setPitch(0);
        assertTrue(target.teleport(targetLocation));
        assertTrue(inspector.teleport(targetLocation.clone().add(0, 0, -1)));
        target.getInventory().setItem(9, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND, 12));
        inspector.getInventory().setItemInMainHand(new org.bukkit.inventory.ItemStack(org.bukkit.Material.SPYGLASS));
        target.simulateSneak(true);
        rightClick(inspector, target);
        awaitMessage(inspector, "deux secondes");
        assertNull(target.nextComponentMessage());
        Thread.sleep(2100);
        rightClick(inspector, target);
        var request = target.nextComponentMessage();
        assertNotNull(request);
        String decline = clickCommand(request.children().getLast());
        server.dispatchCommand(target, decline.substring(1));
        awaitMessage(inspector, "refusé");
        rightClick(inspector, target);
        while (inspector.nextComponentMessage() != null) {}
        do { request = target.nextComponentMessage(); }
        while (request != null && request.children().stream().noneMatch(child -> child.clickEvent() != null));
        assertNotNull(request);
        String accept = clickCommand(request.children().stream().filter(child -> child.clickEvent() != null).findFirst().orElseThrow());
        server.dispatchCommand(inspector, accept.substring(1));
        assertNull(inspector.nextComponentMessage());
        server.dispatchCommand(target, accept.substring(1));
        var choices = inspector.nextComponentMessage();
        assertNotNull(choices);
        assertNull(choices.clickEvent());
        for (var message = inspector.nextComponentMessage(); message != null; message = inspector.nextComponentMessage()) {
            assertNull(message.clickEvent());
            assertTrue(message.children().stream().noneMatch(child -> child.clickEvent() != null));
        }
        assertEquals(12, target.getInventory().getItem(9).getAmount());
    }

    private void rightClick(Player actor, Player target) {
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerInteractEntityEvent(actor, target,
                org.bukkit.inventory.EquipmentSlot.HAND));
    }

    @Test void restraintsApplyThroughItemsAndKeyFreesCuffsOnly() throws Exception {
        stop();
        boot(1, true);
        PlayerMock target = player("Prisonnier");
        createCharacterForComa(target, "Émile Rivière");
        PlayerMock guard = player("Garde");
        createCharacterForComa(guard, "Tobias Leroy");
        assertTrue(guard.teleport(target.getLocation()));
        guard.getInventory().setItemInMainHand(restraintTool("CUFFS"));
        rightClick(guard, target);
        awaitMessage(target, "Entrave posée : menottes");
        guard.getInventory().setItemInMainHand(restraintTool("HOOD"));
        rightClick(guard, target);
        awaitMessage(target, "Entrave posée : cagoule");

        assertTrue(breakIsBlocked(target));
        assertFalse(consumeIsBlocked(target, org.bukkit.Material.BREAD));
        assertFalse(consumeIsBlocked(target, org.bukkit.Material.POTION));
        assertTrue(consumeIsBlocked(target, org.bukkit.Material.MILK_BUCKET));
        var potion = new org.bukkit.event.player.PlayerInteractEvent(target, org.bukkit.event.block.Action.RIGHT_CLICK_AIR,
                new org.bukkit.inventory.ItemStack(org.bukkit.Material.SPLASH_POTION), null, org.bukkit.block.BlockFace.SELF,
                org.bukkit.inventory.EquipmentSlot.HAND);
        potion.setCancelled(false);
        server.getPluginManager().callEvent(potion);
        assertTrue(potion.isCancelled());
        target.simulateSneak(true);
        var swap = new org.bukkit.event.player.PlayerSwapHandItemsEvent(target,
                target.getInventory().getItemInMainHand(), target.getInventory().getItemInOffHand());
        server.getPluginManager().callEvent(swap);
        awaitMessage(target, "plus de 15 blocs");
        assertTrue(swap.isCancelled());

        guard.getInventory().setItemInMainHand(restraintTool("KEY"));
        rightClick(guard, target);
        awaitMessage(target, "Entrave retirée : menottes");
        assertTrue(breakIsBlocked(target));
        guard.getInventory().setItemInMainHand(restraintTool("HOOD"));
        rightClick(guard, target);
        awaitMessage(target, "Entrave retirée : cagoule");
        assertFalse(breakIsBlocked(target));
    }

    private org.bukkit.inventory.ItemStack restraintTool(String name) throws Exception {
        var loader = plugin.getClass().getClassLoader();
        Class<?> apiType = loader.loadClass("fr.wayrift.paper.api.RestraintItems");
        Class<?> kind = loader.loadClass("fr.wayrift.paper.api.RestraintItems$Tool");
        Object api = server.getServicesManager().load(apiType);
        assertNotNull(api);
        Object tool = java.util.Arrays.stream(kind.getEnumConstants()).filter(value -> value.toString().equals(name)).findFirst().orElseThrow();
        return (org.bukkit.inventory.ItemStack) apiType.getMethod("create", kind).invoke(api, tool);
    }

    private boolean breakIsBlocked(Player player) {
        var event = new org.bukkit.event.block.BlockBreakEvent(player.getLocation().getBlock(), player);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    private boolean consumeIsBlocked(Player player, org.bukkit.Material material) {
        var event = new org.bukkit.event.player.PlayerItemConsumeEvent(player, new org.bukkit.inventory.ItemStack(material),
                org.bukkit.inventory.EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    private static String clickCommand(net.kyori.adventure.text.Component component) {
        return ((ClickEvent.Payload.Text) component.clickEvent().payload()).value();
    }

    @Test void staffWipeRequiresPermissionAndResumesAfterFailedInventorySave() throws Exception {
        stop();
        boot(1, true);
        var failSave = new java.util.concurrent.atomic.AtomicBoolean(true);
        PlayerMock target = new PlayerMock(server, "Chef") {
            @Override public void saveData() {
                if (failSave.get()) throw new IllegalStateException("Échec simulé de la sauvegarde joueur.");
            }
        };
        server.addPlayer(target);
        createCharacterForComa(target, "Émile Rivière");
        create(target, "Veilleurs");
        PlayerMock successor = player("Heritier");
        createCharacterForComa(successor, "Alba Mercier");
        server.dispatchCommand(target, "f invite Heritier");
        await(() -> ((java.util.Map<?, ?>) call(group(target, "Veilleurs"), "invitations", new Class<?>[0]))
                .containsKey(successor.getUniqueId()));
        server.dispatchCommand(successor, "f accept Veilleurs");
        await(() -> memberships(successor.getUniqueId()).size() == 1);
        PlayerMock staff = player("Moderateur");
        createCharacterForComa(staff, "Tobias Leroy");
        target.getInventory().setItem(9, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND));
        target.getEnderChest().setItem(0, new org.bukkit.inventory.ItemStack(org.bukkit.Material.GOLD_INGOT));
        target.setLevel(12);
        server.dispatchCommand(staff, "player wipe Chef complet Test de reprise");
        awaitMessage(staff, "pas la permission");
        assertTrue(activeForWipe(target).isPresent());
        staff.addAttachment(plugin, "wayrift.player.admin.wipe", true);
        server.dispatchCommand(staff, "player wipe Chef complet Test de reprise");
        String confirmation = nextWipeClick(staff);
        assertEquals(org.bukkit.Material.DIAMOND, target.getInventory().getItem(9).getType());
        server.dispatchCommand(staff, confirmation.substring(1));
        awaitMessage(target, "Wipe en attente de reprise");
        assertTrue(activeForWipe(target).isPresent());
        assertTrue(memberships(target.getUniqueId()).isEmpty());
        Object survivingGroup = memberships(successor.getUniqueId()).getFirst();
        assertEquals(successor.getUniqueId(), call(survivingGroup, "chiefId", new Class<?>[0]));
        failSave.set(false);
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(target, net.kyori.adventure.text.Component.empty()));
        awaitMessage(target, "Wipe terminé");
        assertTrue(activeForWipe(target).isEmpty());
        assertNull(target.getInventory().getItem(9));
        assertNull(target.getEnderChest().getItem(0));
        assertEquals(12, target.getLevel());
        assertEquals(1, memberships(successor.getUniqueId()).size());
        target.getPersistentDataContainer().remove(new org.bukkit.NamespacedKey(plugin, "last_inventory_wipe"));
        target.getInventory().setItem(9, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND));
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(target, net.kyori.adventure.text.Component.empty()));
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (target.getInventory().getItem(9) != null && System.nanoTime() < deadline) {
            server.getScheduler().performOneTick();
            Thread.sleep(5);
        }
        assertNull(target.getInventory().getItem(9), "Un ancien inventaire joueur doit être réconcilié.");
    }

    @Test void voluntaryWipeUsesTwoDifferentClickConfirmations() throws Exception {
        stop();
        boot(1, true);
        PlayerMock target = new PlayerMock(server, "Cible") {
            @Override public void saveData() {}
        };
        server.addPlayer(target);
        createCharacterForComa(target, "Émile Rivière");
        Object profile = activeForWipe(target).orElseThrow();
        UUID character = (UUID) call(profile, "characterId", new Class<?>[0]);
        server.dispatchCommand(target, "wipe me");
        awaitMessage(target, "quatre heures de coma");
        var driver = (java.sql.Driver) plugin.getClass().getClassLoader().loadClass("org.h2.Driver").getConstructor().newInstance();
        var properties = new java.util.Properties();
        properties.setProperty("user", "sa");
        String database = plugin.getDataFolder().toPath().toAbsolutePath().resolve("groups").toString().replace('\\', '/');
        try (var connection = driver.connect("jdbc:h2:file:" + database + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE", properties);
             var insert = connection.prepareStatement("INSERT INTO wayrift_coma (character_id, episode, started_at, revived) VALUES (?, ?, ?, FALSE)")) {
            insert.setString(1, character.toString());
            insert.setString(2, UUID.randomUUID().toString());
            insert.setLong(3, System.currentTimeMillis() - Duration.ofHours(4).toMillis());
            insert.executeUpdate();
        }
        target.getInventory().setItem(9, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND));
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(target, net.kyori.adventure.text.Component.empty()));
        String offer = nextWipeClick(target);
        server.dispatchCommand(target, offer.substring(1));
        String first = nextWipeClick(target);
        server.dispatchCommand(target, first.substring(1));
        String second = nextWipeClick(target);
        assertNotEquals(first, second);
        assertTrue(activeForWipe(target).isPresent());
        assertNotNull(target.getInventory().getItem(9));
        server.dispatchCommand(target, first.substring(1));
        awaitMessage(target, "Confirmation invalide");
        server.dispatchCommand(target, second.substring(1));
        awaitMessage(target, "Wipe terminé");
        assertTrue(activeForWipe(target).isEmpty());
        assertNull(target.getInventory().getItem(9));
        awaitMessage(target, "Quel est le prénom");
        server.dispatchCommand(target, "f help");
        awaitMessage(target, "Termine ton inscription");
        String confirmation = submitNames(target, "Niels", "Durand");
        server.dispatchCommand(target, confirmation.substring(1));
        awaitMessage(target, "Personnage créé : Niels Durand");
        assertNotEquals(character, call(activeForWipe(target).orElseThrow(), "characterId", new Class<?>[0]));
    }

    @Test void staffIdentityWipeReusesCreationAndPreservesCharacterInventoryAndGroup() throws Exception {
        stop();
        boot(1, true);
        PlayerMock target = player("Cible");
        createCharacterForComa(target, "Émile Rivière");
        var old = activeForWipe(target).orElseThrow();
        UUID character = (UUID) call(old, "characterId", new Class<?>[0]);
        create(target, "Veilleurs");
        target.getInventory().setItem(9, new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND, 3));
        target.getEnderChest().setItem(0, new org.bukkit.inventory.ItemStack(org.bukkit.Material.GOLD_INGOT));
        target.setLevel(12);
        PlayerMock staff = player("Moderateur");
        createCharacterForComa(staff, "Tobias Leroy");
        staff.addAttachment(plugin, "wayrift.player.admin.wipe", true);
        server.dispatchCommand(staff, "player wipe Cible identite Correction de l'identité RP");
        String confirmation = nextWipeClick(staff);
        assertEquals(old, activeForWipe(target).orElseThrow());
        server.dispatchCommand(staff, confirmation.substring(1));
        awaitMessage(target, "Ton identité RP doit être recréée");
        var pending = activeForWipe(target).orElseThrow();
        assertEquals(true, call(pending, "identityRequired", new Class<?>[0]));
        assertEquals("", call(pending, "name", new Class<?>[0]));
        server.getPluginManager().callEvent(new org.bukkit.event.player.PlayerJoinEvent(target, net.kyori.adventure.text.Component.empty()));
        awaitMessage(target, "Quel est le prénom");
        String newIdentity = submitNames(target, "Niels", "Durand");
        assertEquals(pending, activeForWipe(target).orElseThrow());
        server.dispatchCommand(target, newIdentity.substring(1));
        awaitMessage(target, "Personnage créé : Niels Durand");
        var updated = activeForWipe(target).orElseThrow();
        assertEquals(character, call(updated, "characterId", new Class<?>[0]));
        assertEquals(false, call(updated, "identityRequired", new Class<?>[0]));
        assertEquals("Niels Durand", call(updated, "name", new Class<?>[0]));
        assertEquals(1, memberships(target.getUniqueId()).size());
        assertEquals(target.getUniqueId(), call(memberships(target.getUniqueId()).getFirst(), "chiefId", new Class<?>[0]));
        assertEquals(3, target.getInventory().getItem(9).getAmount());
        assertEquals(org.bukkit.Material.GOLD_INGOT, target.getEnderChest().getItem(0).getType());
        assertEquals(12, target.getLevel());
    }

    private java.util.Optional<?> activeForWipe(PlayerMock player) throws Exception {
        var apiType = plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.IdentityApi");
        var identity = server.getServicesManager().load(apiType);
        var active = apiType.getMethod("activeCharacter", UUID.class);
        return (java.util.Optional<?>) ((CompletableFuture<?>) active.invoke(identity, player.getUniqueId()))
                .get(5, java.util.concurrent.TimeUnit.SECONDS);
    }

    private String nextWipeClick(PlayerMock player) throws Exception {
        return nextChatClick(player, "wipe");
    }

    private String nextChatClick(PlayerMock player, String fragment) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            server.getScheduler().performOneTick();
            net.kyori.adventure.text.Component message;
            while ((message = player.nextComponentMessage()) != null) {
                if (message.clickEvent() != null && clickCommand(message).contains(fragment)) return clickCommand(message);
                for (var child : message.children()) {
                    if (child.clickEvent() != null && clickCommand(child).contains(fragment)) return clickCommand(child);
                }
            }
            Thread.sleep(5);
        }
        return fail("Choix attendu : " + fragment);
    }

    @Test void preLoginRefusesUnavailableIdentityStorage() throws Exception {
        UUID accountId = UUID.randomUUID();
        assertEquals(org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result.ALLOWED, preLogin(accountId).getLoginResult());
        var driver = (java.sql.Driver) plugin.getClass().getClassLoader().loadClass("org.h2.Driver").getConstructor().newInstance();
        var properties = new java.util.Properties();
        properties.setProperty("user", "sa");
        String database = plugin.getDataFolder().toPath().toAbsolutePath().resolve("groups").toString().replace('\\', '/');
        try (var connection = driver.connect("jdbc:h2:file:" + database + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE", properties);
             var statement = connection.createStatement()) {
            statement.executeUpdate("ALTER TABLE wayrift_character RENAME TO unavailable_character");
        }
        var refused = preLogin(accountId);
        assertEquals(org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result.KICK_OTHER, refused.getLoginResult());
        assertTrue(refused.getKickMessage().contains("ticket"));
    }

    private org.bukkit.event.player.AsyncPlayerPreLoginEvent preLogin(UUID accountId) throws Exception {
        var event = new org.bukkit.event.player.AsyncPlayerPreLoginEvent("Identite",
                java.net.InetAddress.getLoopbackAddress(), accountId);
        return CompletableFuture.supplyAsync(() -> {
            server.getPluginManager().callEvent(event);
            return event;
        }).get(10, java.util.concurrent.TimeUnit.SECONDS);
    }

    @Test void commandsInviteAndAcceptWithoutDefaultRights() throws Exception {
        PlayerMock chief = player("Chef");
        PlayerMock member = player("Membre");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f invite Membre");
        await(() -> ((java.util.Map<?, ?>) call(memberships(chief.getUniqueId()).getFirst(),
                "invitations", new Class<?>[0])).containsKey(member.getUniqueId()));
        server.dispatchCommand(member, "f accept Aube");
        await(() -> !memberships(member.getUniqueId()).isEmpty());
        Object group = memberships(member.getUniqueId()).getFirst();
        Method allows = java.util.Arrays.stream(group.getClass().getMethods())
                .filter(method -> method.getName().equals("allows")).findFirst().orElseThrow();
        Object invite = java.util.Arrays.stream(allows.getParameterTypes()[1].getEnumConstants())
                .filter(value -> value.toString().equals("INVITE")).findFirst().orElseThrow();
        assertEquals(false, allows.invoke(group, member.getUniqueId(), invite));
    }

    @Test void characterWipeRemovesMembershipAndDissolvesLastGroup() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        CompletableFuture<?> future = (CompletableFuture<?>) call(api, "removeCharacter", new Class<?>[]{UUID.class}, chief.getUniqueId());
        await(future::isDone);
        future.join();
        assertTrue(memberships(chief.getUniqueId()).isEmpty());
    }

    @Test void creationIsNotSilentlyFreeWhenEconomyConnectorIsMissing() throws Exception {
        MockBukkit.unmock();
        boot(2);
        PlayerMock chief = player("Chef");
        server.dispatchCommand(chief, "f create Aube");
        assertTrue(chief.nextMessage().contains("connecteur économique"));
        assertTrue(memberships(chief.getUniqueId()).isEmpty());
    }

    private String confirmationToken(PlayerMock player) {
        String message;
        String found = null;
        while ((message = player.nextMessage()) != null) {
            var matcher = java.util.regex.Pattern.compile("/f confirm ([0-9a-f]{12})").matcher(message);
            if (matcher.find()) found = matcher.group(1);
        }
        assertNotNull(found);
        return found;
    }

    @Test void dissolutionRequiresTwoDistinctConfirmations() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f dissolve");
        String first = confirmationToken(chief);
        server.dispatchCommand(chief, "f confirm " + first);
        assertEquals(1, memberships(chief.getUniqueId()).size());
        String second = confirmationToken(chief);
        assertNotEquals(first, second);
        server.dispatchCommand(chief, "f confirm " + second);
        await(() -> memberships(chief.getUniqueId()).isEmpty());
    }

    @Test void confirmationDoesNotApplyAfterConcurrentGroupChange() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f leave");
        String token = confirmationToken(chief);
        server.dispatchCommand(chief, "f title create officier Officier");
        await(() -> ((java.util.Map<?, ?>) call(memberships(chief.getUniqueId()).getFirst(),
                "titles", new Class<?>[0])).containsKey("officier"));
        server.dispatchCommand(chief, "f confirm " + token);
        assertEquals(1, memberships(chief.getUniqueId()).size());
        boolean refused = false;
        String message;
        while ((message = chief.nextMessage()) != null) if (message.contains("Le groupe a changé")) refused = true;
        assertTrue(refused);
    }

    private Object group(PlayerMock player, String name) {
        return memberships(player.getUniqueId()).stream()
                .filter(value -> name.equals(call(value, "name", new Class<?>[0]))).findFirst().orElseThrow();
    }

    private java.util.Map<?, ?> titles(PlayerMock player, String groupName) {
        return (java.util.Map<?, ?>) call(group(player, groupName), "titles", new Class<?>[0]);
    }

    private java.util.Map<?, ?> memberTitles(PlayerMock player, String groupName, UUID target) {
        var members = (java.util.Map<?, ?>) call(group(player, groupName), "members", new Class<?>[0]);
        return (java.util.Map<?, ?>) call(members.get(target), "titles", new Class<?>[0]);
    }

    private boolean titleHas(PlayerMock player, String groupName, String role, String permission) {
        var permissions = (java.util.Set<?>) call(titles(player, groupName).get(role), "permissions", new Class<?>[0]);
        return permissions.stream().anyMatch(value -> value.toString().equals(permission));
    }

    private void awaitMessage(PlayerMock player, String expected) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            server.getScheduler().performOneTick();
            String message;
            while ((message = player.nextMessage()) != null) if (message.contains(expected)) return;
            Thread.sleep(5);
        }
        fail("Message attendu : " + expected);
    }

    @Test void frenchRoleCommandsCreateGrantAssignAndRemove() throws Exception {
        PlayerMock chief = player("Chef");
        PlayerMock member = player("Membre");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f inviter Membre");
        await(() -> ((java.util.Map<?, ?>) call(group(chief, "Aube"), "invitations", new Class<?>[0])).containsKey(member.getUniqueId()));
        server.dispatchCommand(member, "f accepter Aube");
        await(() -> !memberships(member.getUniqueId()).isEmpty());
        server.dispatchCommand(chief, "f role creer officier");
        await(() -> titles(chief, "Aube").containsKey("officier"));
        assertEquals("officier", call(titles(chief, "Aube").get("officier"), "label", new Class<?>[0]));
        server.dispatchCommand(chief, "f permission officier inviter activer");
        await(() -> titleHas(chief, "Aube", "officier", "INVITE"));
        server.dispatchCommand(chief, "f role attribuer Membre officier");
        await(() -> memberTitles(chief, "Aube", member.getUniqueId()).containsKey("officier"));
        server.dispatchCommand(member, "f membre Membre");
        awaitMessage(member, "Droits effectifs : inviter");
        server.dispatchCommand(chief, "f role retirer Membre officier");
        await(() -> !memberTitles(chief, "Aube", member.getUniqueId()).containsKey("officier"));
        server.dispatchCommand(member, "f membre Membre");
        awaitMessage(member, "Droits effectifs : aucun");
    }

    @Test void permissionAndRoleCommandsWithoutParametersProvideGuidance() throws Exception {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f role");
        awaitMessage(chief, "Attribuer à un membre du groupe");
        server.dispatchCommand(chief, "f permission membre");
        awaitMessage(chief, "rôle Membre (membre)");
    }

    @Test void rolesStayInsideExplicitlySelectedGroup() {
        PlayerMock chief = player("Chef");
        create(chief, "Premier");
        create(chief, "Second");
        server.dispatchCommand(chief, "f choisir Premier");
        server.dispatchCommand(chief, "f role creer officier Officier");
        await(() -> titles(chief, "Premier").containsKey("officier"));
        assertFalse(titles(chief, "Second").containsKey("officier"));
        server.dispatchCommand(chief, "f role attribuer Chef officier");
        await(() -> memberTitles(chief, "Premier", chief.getUniqueId()).containsKey("officier"));
        assertFalse(memberTitles(chief, "Second", chief.getUniqueId()).containsKey("officier"));
    }

    @Test void nonChiefCannotCreateRoleOrGrantHimselfPrivileges() throws Exception {
        PlayerMock chief = player("Chef");
        PlayerMock member = player("Membre");
        create(chief, "Aube");
        server.dispatchCommand(chief, "f inviter Membre");
        await(() -> ((java.util.Map<?, ?>) call(group(chief, "Aube"), "invitations", new Class<?>[0])).containsKey(member.getUniqueId()));
        server.dispatchCommand(member, "f accepter Aube");
        await(() -> !memberships(member.getUniqueId()).isEmpty());
        server.dispatchCommand(member, "f role creer admin");
        awaitMessage(member, "Action réservée au chef");
        assertFalse(titles(chief, "Aube").containsKey("admin"));
        server.dispatchCommand(member, "f permission membre inviter activer");
        awaitMessage(member, "Permission de groupe requise");
        assertFalse(titleHas(chief, "Aube", "membre", "INVITE"));
    }

    @Test void adminCreatesTestClanWithRealOx60IdentityAndCanManageFictionalRoles() throws Exception {
        PlayerMock chief = player("Ox60");
        chief.setOp(true);
        server.dispatchCommand(chief, "f admin test Ox60");
        await(() -> memberships(chief.getUniqueId()).size() == 1);
        awaitMessage(chief, "Groupe Test prêt");
        Object fixture = group(chief, "Test");
        assertEquals(chief.getUniqueId(), call(fixture, "chiefId", new Class<?>[0]));
        var members = (java.util.Map<?, ?>) call(fixture, "members", new Class<?>[0]);
        assertEquals(5, members.size());
        UUID alice = members.entrySet().stream().filter(entry ->
                call(entry.getValue(), "lastKnownName", new Class<?>[0]).equals("TestAlice"))
                .map(entry -> (UUID) entry.getKey()).findFirst().orElseThrow();
        server.dispatchCommand(chief, "f role attribuer TestAlice batisseur");
        await(() -> memberTitles(chief, "Test", alice).containsKey("batisseur"));
        long revision = (long) call(group(chief, "Test"), "revision", new Class<?>[0]);
        server.dispatchCommand(chief, "f admin test Ox60");
        awaitMessage(chief, "Groupe Test prêt");
        assertEquals(revision, call(group(chief, "Test"), "revision", new Class<?>[0]));
        assertEquals(1, memberships(chief.getUniqueId()).size());
    }

    @Test void testClanCommandRequiresAdminAndOnlineOx60() throws Exception {
        PlayerMock player = player("Visiteur");
        server.dispatchCommand(player, "f admin test Ox60");
        awaitMessage(player, "réservée au staff");
        player.setOp(true);
        server.dispatchCommand(player, "f admin test Ox60");
        awaitMessage(player, "Ox60 doit être connecté");
        assertTrue(memberships(player.getUniqueId()).isEmpty());
    }

    @Test void testClanNeverReplacesAnExistingRealGroup() throws Exception {
        PlayerMock owner = player("Proprietaire");
        create(owner, "Test");
        PlayerMock chief = player("Ox60");
        chief.setOp(true);
        server.dispatchCommand(chief, "f admin test Ox60");
        awaitMessage(chief, "rien n'a été remplacé");
        assertTrue(memberships(chief.getUniqueId()).isEmpty());
        assertEquals(owner.getUniqueId(), call(group(owner, "Test"), "chiefId", new Class<?>[0]));
    }

    @Test void testClanIsRefusedOnMysqlEvenWhenCurrentRepositoryIsReady() throws Exception {
        PlayerMock chief = player("Ox60");
        chief.setOp(true);
        plugin.getConfig().set("storage.mode", "mysql");
        server.dispatchCommand(chief, "f admin test Ox60");
        awaitMessage(chief, "jamais à MySQL");
        assertTrue(memberships(chief.getUniqueId()).isEmpty());
    }

    @Test void fictionalMembersAndRoleChangesSurvivePluginRestart() throws Exception {
        PlayerMock chief = player("Ox60");
        chief.setOp(true);
        server.dispatchCommand(chief, "f admin test Ox60");
        await(() -> memberships(chief.getUniqueId()).size() == 1);
        server.dispatchCommand(chief, "f permission officier inviter desactiver");
        await(() -> !titleHas(chief, "Test", "officier", "INVITE"));
        Object originalId = call(group(chief, "Test"), "id", new Class<?>[0]);
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertTrue(plugin.isEnabled());
        api = server.getServicesManager().load(plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.GroupsApi"));
        await(() -> (boolean) call(api, "ready", new Class<?>[0]));
        assertEquals(originalId, call(group(chief, "Test"), "id", new Class<?>[0]));
        assertEquals(5L, call(group(chief, "Test"), "memberCount", new Class<?>[0]));
        assertFalse(titleHas(chief, "Test", "officier", "INVITE"));
    }

    @Test void invalidStorageConfigurationFailsClosedBeforeRegisteringApi() throws Exception {
        server.getPluginManager().disablePlugin(plugin);
        plugin.getConfig().set("storage.mode", "h3");
        server.getPluginManager().enablePlugin(plugin);
        assertFalse(plugin.isEnabled());
        assertNull(server.getServicesManager().load(plugin.getClass().getClassLoader().loadClass("fr.wayrift.paper.api.GroupsApi")));
    }

    private String messages(PlayerMock player) {
        var lines = new java.util.ArrayList<String>();
        String message;
        while ((message = player.nextMessage()) != null) lines.add(message.replaceAll("(?i)§[0-9a-fk-orx]", ""));
        return String.join("\n", lines);
    }

    @Test void listShowsSeparateMembershipCardsWithCountsMoneyStatusAndRoleLabels() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        create(chief, "Brume");
        server.dispatchCommand(chief, "f choisir Aube");
        server.dispatchCommand(chief, "f role creer officier Commandant");
        await(() -> titles(chief, "Aube").containsKey("officier"));
        server.dispatchCommand(chief, "f role attribuer Chef officier");
        await(() -> memberTitles(chief, "Aube", chief.getUniqueId()).containsKey("officier"));
        messages(chief);
        server.dispatchCommand(chief, "f list");
        String output = messages(chief);
        assertTrue(output.contains("Membres : 1/15"));
        assertEquals(2, output.split("Argent total du groupe", -1).length - 1);
        assertTrue(output.contains("banque non implémentée"));
        assertTrue(output.contains("Rangs du joueur : Chef, Membre, Commandant"));
        assertTrue(output.indexOf("Commandant") < output.indexOf("Brume [détails]"));
        assertTrue(output.contains("Rangs du joueur : Chef, Membre"));
    }

    @Test void publicDirectoryIsPaginatedAndAvailableWithoutMembership() {
        for (int index = 0; index < 9; index++) create(player("Chef" + index), "Faction" + index);
        PlayerMock visitor = player("Visiteur");
        server.dispatchCommand(visitor, "f factions");
        String first = messages(visitor);
        assertTrue(first.contains("Toutes les factions : 9 · page 1/2"));
        assertTrue(first.contains("Faction0"));
        assertFalse(first.contains("Faction8"));
        assertTrue(first.contains("Page suivante"));
        server.dispatchCommand(visitor, "f annuaire 2");
        String second = messages(visitor);
        assertTrue(second.contains("Faction8"));
        assertFalse(second.contains("Faction0"));
        server.dispatchCommand(visitor, "f factions 3");
        assertTrue(messages(visitor).contains("page de 1 à 2"));
    }

    @Test void playerLookupFindsBothGroupsByNameOrUuidWithoutChangingSelection() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube");
        create(chief, "Brume");
        server.dispatchCommand(chief, "f choisir Brume");
        messages(chief);
        server.dispatchCommand(chief, "f joueur Chef");
        String byName = messages(chief);
        assertTrue(byName.contains("Factions de Chef : 2"));
        assertTrue(byName.contains("Aube [détails]"));
        assertTrue(byName.contains("Brume [détails]"));
        assertFalse(byName.contains("[sélectionner]"));
        server.dispatchCommand(chief, "f joueur " + chief.getUniqueId());
        assertTrue(messages(chief).contains(": 2"));
        server.dispatchCommand(chief, "f info");
        assertTrue(messages(chief).contains("Faction : Brume"));
    }

    @Test void playerLookupFindsFictionalOfflineMemberAndReportsUnknownPlayers() {
        PlayerMock chief = player("Ox60");
        chief.setOp(true);
        server.dispatchCommand(chief, "f admin test Ox60");
        await(() -> memberships(chief.getUniqueId()).size() == 1);
        PlayerMock visitor = player("Visiteur");
        server.dispatchCommand(visitor, "f joueur testalice");
        String found = messages(visitor);
        assertTrue(found.contains("Factions de testalice : 1"));
        assertTrue(found.contains("Rangs du joueur : Membre, Officier"));
        server.dispatchCommand(visitor, "f joueur Inconnu");
        assertTrue(messages(visitor).contains("Essayez son UUID"));
        server.dispatchCommand(visitor, "f joueur " + UUID.randomUUID());
        assertTrue(messages(visitor).contains(": 0"));
    }

    @Test void namedInfoSupportsSpacesAndDoesNotRequireMembershipOrChangeGroup() {
        PlayerMock chief = player("Chef");
        create(chief, "Aube Blanche");
        PlayerMock visitor = player("Visiteur");
        server.dispatchCommand(visitor, "f faction Aube Blanche");
        String detail = messages(visitor);
        assertTrue(detail.contains("Faction : Aube Blanche"));
        assertTrue(detail.contains("chef : Chef"));
        assertTrue(detail.contains("Création :"));
        assertTrue(detail.contains("Rôles définis : 1"));
        assertFalse(detail.contains("Sélectionner cette faction"));
        server.dispatchCommand(visitor, "f info");
        assertTrue(messages(visitor).contains("Aucun groupe"));
    }

    @Test void emptyDirectoryRemainsInformative() {
        PlayerMock visitor = player("Visiteur");
        server.dispatchCommand(visitor, "f factions");
        assertTrue(messages(visitor).contains("Toutes les factions : 0 · page 1/1"));
        server.dispatchCommand(visitor, "f joueur Visiteur");
        assertTrue(messages(visitor).contains("Factions de Visiteur : 0"));
    }
}
