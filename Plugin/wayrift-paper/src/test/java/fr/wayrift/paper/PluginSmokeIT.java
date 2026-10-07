package fr.wayrift.paper;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.configuration.file.YamlConfiguration;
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

    @BeforeEach void start() throws Exception { boot(1); }
    @AfterEach void stop() { MockBukkit.unmock(); }

    private void boot(int season) throws Exception {
        server = MockBukkit.mock();
        plugin = (JavaPlugin) MockBukkit.loadJar(System.getProperty("wayrift.test.jar"));
        YamlConfiguration configuration = YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(
                plugin.getResource("config.yml"), java.nio.charset.StandardCharsets.UTF_8));
        configuration.set("storage.mode", "h2");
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
