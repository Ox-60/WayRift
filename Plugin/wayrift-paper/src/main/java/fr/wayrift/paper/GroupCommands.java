package fr.wayrift.paper;

import fr.wayrift.groups.application.Confirmations;
import fr.wayrift.groups.application.GroupApplication;
import fr.wayrift.groups.application.GroupChange;
import fr.wayrift.groups.domain.*;
import fr.wayrift.paper.api.GroupsUi;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.CompletionException;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

final class GroupCommands implements CommandExecutor, TabCompleter, Listener {
    private static final List<String> COMMANDS = List.of("help", "create", "list", "use", "info", "members", "factions", "joueur",
            "invite", "accept", "decline", "kick", "titles", "title", "permissions", "permission",
            "heir", "transfer", "leave", "dissolve", "confirm", "cancel", "menu",
            "aide", "creer", "roles", "role", "membre", "choisir", "membres", "inviter", "accepter");
    private final WayRiftPlugin plugin;
    private final GroupApplication application;
    private final GroupOperations operations;
    private final Confirmations confirmations;
    private final Clock clock;
    private final GroupRolesHelp rolesHelp;
    private final GroupInformation information;
    private final Map<UUID, UUID> selected = new HashMap<>();

    GroupCommands(WayRiftPlugin plugin, GroupApplication application, GroupOperations operations, Clock clock) {
        this.plugin = plugin;
        this.application = application;
        this.operations = operations;
        this.clock = clock;
        rolesHelp = new GroupRolesHelp(plugin.getConfig().getString("messages.prefix", "[WayRift] "));
        information = new GroupInformation(plugin.getConfig().getString("messages.prefix", "[WayRift] "), plugin.settings().rules());
        confirmations = new Confirmations(clock, plugin.settings().confirmationLifetime());
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("creategroupe")) {
            String[] expanded = new String[args.length + 1];
            expanded[0] = "create";
            System.arraycopy(args, 0, expanded, 1, args.length);
            args = expanded;
        }
        args = GroupCommandSyntax.normalize(args);
        try {
            if (!sender.hasPermission("wayrift.groups.use")) throw new GroupException("access-denied", "Accès à la gestion des groupes refusé.");
            String action = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
            if (action.equals("help")) { GroupHelp.show(sender, page(args, 1)); return true; }
            if (action.equals("admin")) {
                if (!sender.hasPermission("wayrift.groups.admin")) throw new GroupException("access-denied", "Commande réservée au staff.");
                if (args.length >= 2 && args[1].equalsIgnoreCase("test")) {
                    createTestGroup(sender, args);
                    return true;
                }
                require(args.length == 2 && args[1].equalsIgnoreCase("status"), "/f admin status");
                reply(sender, "Stockage : " + (application.ready() ? "prêt" : "indisponible")
                        + ". Configuration : redémarrage nécessaire après modification.", false);
                return true;
            }
            if (!(sender instanceof Player player)) throw new GroupException("player-only", "Cette commande doit être utilisée en jeu.");
            if (action.equals("cancel")) { confirmations.clear(player.getUniqueId()); reply(player, "Demande annulée.", false); return true; }
            application.snapshot();
            dispatch(player, action, args);
        } catch (GroupException error) { failure(sender, error); }
        catch (IllegalArgumentException error) { reply(sender, "Paramètre invalide. Consultez /f help.", true); }
        return true;
    }

    private void createTestGroup(CommandSender sender, String[] args) {
        require(args.length == 2 || (args.length == 3 && args[2].equalsIgnoreCase("Ox60")), "/f admin test [Ox60]");
        if (!PluginSettings.storageMode(plugin.getConfig()).equals("h2")) {
            throw new GroupException("test-storage", "La démonstration est réservée au stockage local h2, jamais à MySQL.");
        }
        application.snapshot();
        Player chief = plugin.getServer().getPlayerExact("Ox60");
        if (chief == null) throw new GroupException("player-missing", "Ox60 doit être connecté pour utiliser son véritable UUID.");
        UUID chiefId = chief.getUniqueId();
        String chiefName = chief.getName();
        application.mutate(chiefId, "admin-test-create", registry -> {
            if (registry.nameExists(TestGroupFixture.NAME)) {
                Group existing = registry.find(TestGroupFixture.NAME);
                if (existing.id().equals(TestGroupFixture.GROUP_ID) && existing.chiefId().equals(chiefId)) return List.of();
                throw new GroupException("test-name-taken", "Le nom Test appartient déjà à un groupe : rien n'a été remplacé.");
            }
            return List.of(GroupChange.create(TestGroupFixture.create(registry, operations, chiefId, chiefName)));
        }).whenComplete((changes, error) -> plugin.onMain(() -> {
            if (error != null) { failure(sender, error); return; }
            selected.put(chiefId, TestGroupFixture.GROUP_ID);
            reply(sender, "Groupe Test prêt : Ox60 chef, quatre membres fictifs. /f choisir Test puis /f membres, /f role et /f membre TestAlice.", false);
            if (!sender.equals(chief)) reply(chief, "Le groupe de démonstration Test est sélectionné. /f membres pour commencer.", false);
        }));
    }

    private void dispatch(Player player, String action, String[] args) {
        UUID actor = player.getUniqueId();
        String actorName = player.getName();
        switch (action) {
            case "create" -> {
                require(args.length >= 2, "/f create <nom>");
                if (plugin.settings().creationCost() != 0) throw new GroupException("economy-unavailable",
                        "Création payante (" + plugin.settings().creationCost() + "¢) indisponible : connecteur économique non installé.");
                String name = tail(args, 1);
                mutate(player, "create", registry -> List.of(GroupChange.create(operations.create(registry, actor, actorName, name))),
                        changes -> selected.put(actor, changes.getFirst().groupId()));
            }
            case "list" -> {
                require(args.length == 1, "/f list");
                List<Group> groups = application.snapshot().forPlayer(actor);
                reply(player, "Vos groupes : " + groups.size() + "/" + plugin.settings().rules().maxMemberships(), false);
                for (Group group : groups) information.membership(player, group, actor, true);
                for (Group group : application.snapshot().all()) {
                    GroupInvitation invitation = group.invitations().get(actor);
                    if (invitation != null && invitation.expiresAt() > clock.millis()) {
                        player.sendMessage(Component.text("Invitation : " + group.name() + " [accepter]", NamedTextColor.YELLOW)
                                .clickEvent(ClickEvent.runCommand("/f accept " + group.name())));
                    }
                }
            }
            case "use" -> {
                require(args.length >= 2, "/f use <nom>");
                Group group = application.snapshot().find(tail(args, 1));
                requireMember(group, actor);
                selected.put(actor, group.id());
                confirmations.clear(actor);
                reply(player, "Groupe courant : " + group.name(), false);
            }
            case "info" -> {
                information.detail(player, args.length == 1 ? current(player) : application.snapshot().find(tail(args, 1)));
            }
            case "factions" -> {
                require(args.length <= 2, "/f factions [page]");
                information.directory(player, List.copyOf(application.snapshot().all()), page(args, 1));
            }
            case "player" -> {
                require(args.length == 2, "/f joueur <pseudo|UUID>");
                UUID target = findPlayer(args[1]);
                List<Group> groups = application.snapshot().forPlayer(target);
                reply(player, "Factions de " + args[1] + " : " + groups.size(), false);
                for (Group group : groups) information.membership(player, group, target, false);
            }
            case "members" -> {
                List<String> lines = current(player).members().values().stream()
                        .sorted(Comparator.comparing(GroupMember::joinedAt).thenComparing(GroupMember::lastKnownName))
                        .map(member -> member.lastKnownName() + " · " + (member.kind() == MemberKind.MEMBER ? "membre" : "adhérent")
                                + " · " + String.join(", ", new TreeSet<>(member.titles().keySet()))).toList();
                showPage(player, "Membres", lines, page(args, 1));
            }
            case "member" -> {
                require(args.length == 2, "/f membre <joueur du groupe|UUID>");
                Group group = current(player);
                rolesHelp.member(player, group, memberId(group, args[1]));
            }
            case "invite" -> {
                require(args.length == 2 || args.length == 3, "/f invite <joueur connecté> [membre|adherent]");
                Player target = plugin.getServer().getPlayerExact(args[1]);
                if (target == null) throw new GroupException("player-missing", "Le joueur doit être connecté pour recevoir cette invitation.");
                MemberKind kind = args.length == 2 ? MemberKind.MEMBER : switch (args[2].toLowerCase(Locale.ROOT)) {
                    case "membre", "member" -> MemberKind.MEMBER;
                    case "adherent", "adhérent", "supporter" -> MemberKind.SUPPORTER;
                    default -> throw new GroupException("usage", "/f invite <joueur> membre|adherent");
                };
                UUID targetId = target.getUniqueId();
                String targetName = target.getName();
                Group group = current(player);
                update(player, group, "invite", latest -> operations.invite(latest, actor, targetId, targetName, kind),
                        changes -> {
                            if (target.isOnline()) target.sendMessage(Component.text("Invitation de " + group.name() + " [accepter]", NamedTextColor.YELLOW)
                                    .clickEvent(ClickEvent.runCommand("/f accept " + group.name())));
                        });
            }
            case "accept", "decline" -> {
                require(args.length >= 2, "/f " + action + " <groupe>");
                String name = tail(args, 1);
                mutate(player, action, registry -> {
                    Group group = registry.find(name);
                    return List.of(GroupChange.update(group, action.equals("accept")
                            ? operations.accept(registry, group, actor, actorName) : operations.decline(group, actor)));
                }, changes -> {
                    if (action.equals("accept")) selected.put(actor, changes.getFirst().groupId());
                });
            }
            case "kick" -> {
                require(args.length == 2, "/f kick <membre>");
                Group group = current(player);
                UUID target = memberId(group, args[1]);
                update(player, group, "kick", latest -> operations.kick(latest, actor, target), ignored -> {});
            }
            case "titles" -> showPage(player, "Titres", current(player).titles().values().stream()
                    .sorted(Comparator.comparing(GroupTitle::id))
                    .map(title -> title.id() + " · " + title.label() + " · " + title.permissions().stream()
                            .map(GroupPermission::key).sorted().reduce((first, second) -> first + ", " + second).orElse("aucun droit"))
                    .toList(), page(args, 1));
            case "permissions" -> {
                Group group = current(player);
                showPage(player, "Droits (territoire/coffre : connecteurs futurs)", Arrays.stream(GroupPermission.values())
                        .map(permission -> permission.key() + " · " + (group.allows(actor, permission) ? "acquis" : "non acquis"))
                        .toList(), page(args, 1));
            }
            case "title" -> title(player, args);
            case "permission" -> {
                if (args.length == 1) { rolesHelp.overview(player, current(player)); return; }
                if (args.length == 2 || args.length == 3) {
                    rolesHelp.title(player, current(player), args[1].toLowerCase(Locale.ROOT), page(args, 2));
                    return;
                }
                require(args.length == 4 && (args[3].equalsIgnoreCase("on") || args[3].equalsIgnoreCase("off")),
                        "/f permission <role> [page] OU /f permission <role> <droit> activer|desactiver");
                GroupPermission permission = GroupPermission.parse(args[2]);
                update(player, current(player), "permission", latest -> operations.permission(latest, actor,
                        args[1].toLowerCase(Locale.ROOT), permission, args[3].equalsIgnoreCase("on")), ignored -> {});
            }
            case "heir" -> {
                require(args.length == 2, "/f heir <membre|none>");
                Group group = current(player);
                UUID target = args[1].equalsIgnoreCase("none") ? null : memberId(group, args[1]);
                update(player, group, "heir", latest -> operations.designateHeir(latest, actor, target), ignored -> {});
            }
            case "leave", "dissolve", "transfer" -> {
                Group group = current(player);
                String pendingAction = action;
                if (action.equals("transfer")) {
                    require(args.length == 2, "/f transfer <membre>");
                    UUID target = memberId(group, args[1]);
                    operations.transfer(group, actor, target);
                    pendingAction = "transfer:" + target;
                } else if (action.equals("dissolve")) GroupOperations.requireChief(group, actor);
                else operations.depart(group, actor, DepartureCause.LEAVE);
                reply(player, action.equals("dissolve") || (action.equals("leave") && group.memberCount() == 1
                        && group.members().get(actor).kind() == MemberKind.MEMBER)
                        ? "Attention : dissolution définitive du groupe et suppression des appartenances."
                        : action.equals("transfer") ? "Vous serez rétrogradé au titre membre." : "Vous allez quitter ce groupe.", true);
                prompt(player, confirmations.request(actor, group.id(), group.revision(), pendingAction,
                        action.equals("dissolve") ? 2 : 1));
            }
            case "confirm" -> confirm(player, args);
            case "menu" -> menu(player);
            default -> throw new GroupException("unknown-command", "Commande inconnue. Utilisez /f help.");
        }
    }

    private void title(Player player, String[] args) {
        Group group = current(player);
        if (args.length == 1) { rolesHelp.overview(player, group); return; }
        require(args.length >= 3, "/f role creer|voir|supprimer|attribuer|retirer|membres ...");
        UUID actor = player.getUniqueId();
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "create" -> {
                String label = args.length >= 4 ? tail(args, 3) : args[2];
                update(player, group, "title-create", latest -> operations.createTitle(latest, actor, args[2], label), ignored -> {});
            }
            case "show" -> rolesHelp.title(player, group, args[2].toLowerCase(Locale.ROOT), page(args, 3));
            case "members" -> {
                String titleId = args[2].toLowerCase(Locale.ROOT);
                if (!group.titles().containsKey(titleId)) throw new GroupException("title-missing", "Rôle introuvable.");
                showPage(player, group.name() + " · membres du rôle " + titleId, group.members().values().stream()
                        .filter(member -> member.titles().containsKey(titleId))
                        .sorted(Comparator.comparing(GroupMember::lastKnownName))
                        .map(member -> member.lastKnownName() + " · " + member.playerId()).toList(), page(args, 3));
            }
            case "delete" -> {
                require(args.length == 3, "/f title delete <id>");
                update(player, group, "title-delete", latest -> operations.deleteTitle(latest, actor,
                        args[2].toLowerCase(Locale.ROOT)), ignored -> {});
            }
            case "give", "take" -> {
                require(args.length == 4, "/f title give|take <membre> <titre>");
                UUID target = memberId(group, args[2]);
                update(player, group, "title-assign", latest -> operations.assignTitle(latest, actor, target,
                        args[3].toLowerCase(Locale.ROOT), args[1].equalsIgnoreCase("give")), ignored -> {});
            }
            default -> throw new GroupException("usage", "/f role creer|voir|supprimer|attribuer|retirer|membres ...");
        }
    }

    private void confirm(Player player, String[] args) {
        require(args.length == 2, "/f confirm <code>");
        UUID actor = player.getUniqueId();
        Confirmations.Pending pending = confirmations.consume(actor, args[1]);
        Group group = application.snapshot().require(pending.groupId());
        requireMember(group, actor);
        verifyRevision(group, pending);
        if (pending.steps() > 1) {
            GroupOperations.requireChief(group, actor);
            reply(player, "Deuxième confirmation : cette dissolution est irréversible.", true);
            prompt(player, confirmations.request(actor, group.id(), group.revision(), pending.action(), pending.steps() - 1));
            return;
        }
        update(player, group, "confirm-" + pending.action().split(":")[0], latest -> {
            verifyRevision(latest, pending);
            if (pending.action().equals("leave")) return operations.depart(latest, actor, DepartureCause.LEAVE);
            if (pending.action().equals("dissolve")) return operations.dissolve(latest, actor);
            if (pending.action().startsWith("transfer:")) return operations.transfer(latest, actor,
                    UUID.fromString(pending.action().substring("transfer:".length())));
            throw new GroupException("confirmation-invalid", "Action de confirmation invalide.");
        }, ignored -> {});
    }

    private void menu(Player player) {
        Group group = current(player);
        if (!plugin.getServer().getPluginManager().isPluginEnabled("UltimateUI")) {
            throw new GroupException("ui-unavailable", "Ultimate UI n'est pas chargé. Utilisez /f help.");
        }
        GroupsUi provider = plugin.getServer().getServicesManager().load(GroupsUi.class);
        if (provider != null) { provider.open(player, group); return; }
        String command = plugin.settings().uiCommand().strip();
        if (command.isEmpty()) throw new GroupException("ui-unavailable", "Connecteur Ultimate UI non configuré. Utilisez /f help.");
        if (command.startsWith("/")) command = command.substring(1);
        command = command.replace("{player}", player.getName()).replace("{group_id}", group.id().toString());
        if (!plugin.getServer().dispatchCommand(player, command)) {
            throw new GroupException("ui-unavailable", "La commande Ultimate UI configurée n'a pas abouti.");
        }
    }

    private Group current(Player player) {
        UUID actor = player.getUniqueId();
        List<Group> groups = application.snapshot().forPlayer(actor);
        UUID id = selected.get(actor);
        if (id != null) for (Group group : groups) if (group.id().equals(id)) return group;
        selected.remove(actor);
        if (groups.size() == 1) return groups.getFirst();
        if (groups.isEmpty()) throw new GroupException("no-group", "Aucun groupe. Utilisez /f create ou /f accept.");
        throw new GroupException("select-group", "Choisissez votre groupe avec /f use <nom>. Voir /f list.");
    }

    private void update(Player player, Group group, String action, UnaryOperator<Group> operation,
                        java.util.function.Consumer<List<GroupChange>> callback) {
        UUID actor = player.getUniqueId();
        mutate(player, action, registry -> {
            Group latest = registry.require(group.id());
            requireMember(latest, actor);
            return List.of(GroupChange.update(latest, operation.apply(latest)));
        }, callback);
    }

    private void mutate(Player player, String action, Function<GroupRegistry, List<GroupChange>> operation,
                        java.util.function.Consumer<List<GroupChange>> callback) {
        application.mutate(player.getUniqueId(), action, operation).whenComplete((changes, error) -> plugin.onMain(() -> {
            if (!player.isOnline()) return;
            if (error != null) { failure(player, error); return; }
            callback.accept(changes);
            reply(player, plugin.getConfig().getString("messages.success", "Modification enregistrée."), false);
        }));
    }

    private void prompt(Player player, Confirmations.Pending pending) {
        player.sendMessage(Component.text("[Confirmer · étape " + (pending.steps() == 2 ? "1/2" : "finale") + "]", NamedTextColor.GOLD)
                .clickEvent(ClickEvent.runCommand("/f confirm " + pending.token())));
        reply(player, "/f confirm " + pending.token() + " · expire dans "
                + plugin.settings().confirmationLifetime().toSeconds() + " s · /f cancel pour annuler.", false);
    }

    private void failure(CommandSender sender, Throwable error) {
        while (error instanceof CompletionException && error.getCause() != null) error = error.getCause();
        if (error instanceof GroupException groupError) {
            reply(sender, plugin.getConfig().getString("messages.errors." + groupError.code(), groupError.getMessage()), true);
        } else {
            reply(sender, plugin.getConfig().getString("messages.storage-error", "Échec du stockage : contactez le staff."), true);
            plugin.getLogger().warning("Opération de groupe refusée : " + error.getClass().getSimpleName());
        }
    }

    private void reply(CommandSender sender, String message, boolean error) {
        sender.sendMessage(Component.text(plugin.getConfig().getString("messages.prefix", "[WayRift] ") + message,
                error ? NamedTextColor.RED : NamedTextColor.GRAY));
    }

    private void showPage(Player player, String label, List<String> lines, int page) {
        int pages = Math.max(1, (lines.size() + 7) / 8);
        require(page >= 1 && page <= pages, "Page comprise entre 1 et " + pages);
        reply(player, label + " · " + page + "/" + pages, false);
        lines.stream().skip((page - 1L) * 8).limit(8).forEach(line -> reply(player, line, false));
    }

    private static int page(String[] args, int index) { return args.length > index ? Integer.parseInt(args[index]) : 1; }
    private static String tail(String[] args, int index) { return String.join(" ", Arrays.copyOfRange(args, index, args.length)); }
    private static void require(boolean condition, String usage) { if (!condition) throw new GroupException("usage", usage); }
    private static void requireMember(Group group, UUID actor) {
        if (!group.members().containsKey(actor)) throw new GroupException("member-required", "Vous n'appartenez pas à ce groupe.");
    }
    private static void verifyRevision(Group group, Confirmations.Pending pending) {
        if (group.revision() != pending.revision()) throw new GroupException("confirmation-stale", "Le groupe a changé. Relancez la demande avant de confirmer.");
    }
    private static UUID memberId(Group group, String value) {
        List<UUID> matches = new ArrayList<>();
        for (GroupMember member : group.members().values()) {
            if (member.playerId().toString().equalsIgnoreCase(value)) return member.playerId();
            if (member.lastKnownName().equalsIgnoreCase(value)) matches.add(member.playerId());
        }
        if (matches.size() == 1) return matches.getFirst();
        if (matches.size() > 1) throw new GroupException("member-ambiguous", "Plusieurs membres portent ce nom mémorisé. Utilisez leur UUID.");
        throw new GroupException("member-missing", "Membre introuvable. Consultez /f members ou utilisez son UUID.");
    }

    private UUID findPlayer(String value) {
        try { return UUID.fromString(value); }
        catch (IllegalArgumentException ignored) {}
        Player online = plugin.getServer().getPlayerExact(value);
        if (online != null) return online.getUniqueId();
        Set<UUID> matches = new HashSet<>();
        for (Group group : application.snapshot().all()) for (GroupMember member : group.members().values()) {
            if (member.lastKnownName().equalsIgnoreCase(value)) matches.add(member.playerId());
        }
        if (matches.size() == 1) return matches.iterator().next();
        if (matches.size() > 1) throw new GroupException("player-ambiguous", "Plusieurs identités correspondent à ce pseudo mémorisé. Utilisez l'UUID.");
        throw new GroupException("player-missing", "Joueur absent des factions enregistrées et non connecté. Essayez son UUID.");
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        UUID player = event.getPlayer().getUniqueId();
        selected.remove(player);
        confirmations.clear(player);
    }

    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("wayrift.groups.use")) return List.of();
        if (args.length == 0) return COMMANDS;
        String enteredAction = args[0];
        String enteredPrefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        args = GroupCommandSyntax.normalize(args);
        List<String> candidates = new ArrayList<>();
        if (args.length == 1) {
            candidates.addAll(COMMANDS);
            if (sender.hasPermission("wayrift.groups.admin")) candidates.add("admin");
        } else if (args[0].equalsIgnoreCase("help")) candidates.addAll(List.of("1", "2", "3", "4"));
        else if (args[0].equalsIgnoreCase("admin") && sender.hasPermission("wayrift.groups.admin")) {
            if (args.length == 2) candidates.addAll(List.of("status", "test"));
            else if (args.length == 3 && args[1].equalsIgnoreCase("test")) candidates.add("Ox60");
        }
        else if (sender instanceof Player player && application.ready()) {
            try {
                String action = args[0].toLowerCase(Locale.ROOT);
                if (action.equals("factions") && args.length == 2) {
                    int pages = Math.max(1, (application.snapshot().all().size() + 7) / 8);
                    for (int index = 1; index <= pages; index++) candidates.add(String.valueOf(index));
                }
                else if (action.equals("player") && args.length == 2) {
                    plugin.getServer().getOnlinePlayers().forEach(target -> candidates.add(target.getName()));
                    application.snapshot().all().forEach(group -> group.members().values().forEach(member -> candidates.add(member.lastKnownName())));
                }
                else if (action.equals("invite") && args.length == 2) plugin.getServer().getOnlinePlayers().forEach(target -> candidates.add(target.getName()));
                else if (action.equals("invite") && args.length == 3) candidates.addAll(List.of("membre", "adherent"));
                else if (action.equals("use") || action.equals("accept") || action.equals("decline") || action.equals("info")) {
                    Collection<Group> groups = action.equals("info") ? application.snapshot().all()
                            : action.equals("use") ? application.snapshot().forPlayer(player.getUniqueId())
                            : application.snapshot().all().stream().filter(group -> group.invitations().containsKey(player.getUniqueId())).toList();
                    String prefix = args.length <= 2 ? "" : tail(Arrays.copyOf(args, args.length - 1), 1) + " ";
                    for (Group group : groups) if (group.name().startsWith(prefix)) candidates.add(group.name().substring(prefix.length()));
                } else if (action.equals("title") && args.length == 2) {
                    candidates.addAll(List.of("create", "delete", "give", "take", "show", "members"));
                    if (!enteredAction.equalsIgnoreCase("title")) candidates.addAll(List.of("creer", "supprimer", "attribuer", "retirer", "voir", "membres"));
                }
                else if (action.equals("permission") && args.length == 3) Arrays.stream(GroupPermission.values()).forEach(permission -> candidates.add(permission.key()));
                else if (action.equals("permission") && args.length == 4) candidates.addAll(List.of("on", "off", "activer", "desactiver"));
                else if ((action.equals("permission") && args.length == 2) || (action.equals("title")
                        && ((args.length == 4 && List.of("give", "take").contains(args[1]))
                        || (args.length == 3 && List.of("delete", "show", "members").contains(args[1]))))) candidates.addAll(current(player).titles().keySet());
                else if (List.of("kick", "heir", "transfer", "member").contains(action)
                        || (action.equals("title") && args.length == 3 && List.of("give", "take").contains(args[1]))) {
                    current(player).members().values().forEach(member -> candidates.add(member.lastKnownName()));
                    if (action.equals("heir")) candidates.add("none");
                }
            } catch (GroupException ignored) { return List.of(); }
        }
        return candidates.stream().filter(value -> value.toLowerCase(Locale.ROOT).startsWith(enteredPrefix)).distinct().sorted().toList();
    }
}
