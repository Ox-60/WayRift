package fr.wayrift.paper;

import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupException;
import fr.wayrift.groups.domain.GroupMember;
import fr.wayrift.groups.domain.GroupRules;
import fr.wayrift.groups.domain.GroupTitle;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

final class GroupInformation {
    private static final int PAGE_SIZE = 8;
    private final String prefix;
    private final GroupRules rules;

    GroupInformation(String prefix, GroupRules rules) { this.prefix = prefix; this.rules = rules; }

    void membership(CommandSender viewer, Group group, UUID target, boolean selectable) {
        Component title = Component.text(group.name(), NamedTextColor.GOLD)
                .append(Component.text(" [détails]", NamedTextColor.AQUA)
                        .clickEvent(ClickEvent.runCommand("/f info " + group.name())));
        if (selectable) title = title.append(Component.text(" [sélectionner]", NamedTextColor.GREEN)
                .clickEvent(ClickEvent.runCommand("/f choisir " + group.name())));
        viewer.sendMessage(title);
        line(viewer, population(group));
        line(viewer, "Argent total du groupe : indisponible (banque non implémentée).");
        line(viewer, "Rangs du joueur : " + ranks(group, target));
    }

    void directory(CommandSender viewer, List<Group> groups, int page) {
        List<Group> sorted = groups.stream().sorted(Comparator.comparing(Group::name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Group::id)).toList();
        int pages = Math.max(1, (sorted.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page < 1 || page > pages) throw new GroupException("usage", "/f factions <page de 1 à " + pages + ">");
        line(viewer, "Toutes les factions : " + sorted.size() + " · page " + page + "/" + pages);
        sorted.stream().skip((page - 1L) * PAGE_SIZE).limit(PAGE_SIZE).forEach(group -> viewer.sendMessage(
                Component.text(group.name() + " · " + population(group) + " · chef : " + chiefName(group), NamedTextColor.AQUA)
                        .clickEvent(ClickEvent.runCommand("/f info " + group.name()))));
        if (page > 1) navigation(viewer, "[Page précédente]", "/f factions " + (page - 1));
        if (page < pages) navigation(viewer, "[Page suivante]", "/f factions " + (page + 1));
    }

    void detail(CommandSender viewer, Group group) {
        line(viewer, "Faction : " + group.name() + " · " + switch (group.tier()) {
            case GROUP -> "Groupe";
            case ORGANIZATION_SIMPLE -> "Organisation simple";
            case ORGANIZATION_ADVANCED -> "Organisation avancée";
        });
        line(viewer, population(group) + " · chef : " + chiefName(group));
        line(viewer, "Argent total du groupe : indisponible (banque non implémentée).");
        line(viewer, "Création : " + DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC)
                .format(Instant.ofEpochMilli(group.createdAt())) + " (UTC)");
        line(viewer, "Héritier de groupe : " + (group.heirId() == null ? "aucun" : group.members().get(group.heirId()).lastKnownName()));
        line(viewer, "Rôles définis : " + group.titles().size());
        group.titles().values().stream().sorted(Comparator.comparing(GroupTitle::id)).limit(PAGE_SIZE).forEach(title -> {
            long count = group.members().values().stream().filter(member -> member.titles().containsKey(title.id())).count();
            line(viewer, "  " + title.label() + " (" + title.id() + ") · " + count + " membre(s)");
        });
        if (group.titles().size() > PAGE_SIZE) line(viewer, "Seuls les 8 premiers rôles sont affichés dans ce résumé.");
        if (viewer instanceof org.bukkit.entity.Player player && group.members().containsKey(player.getUniqueId())) {
            navigation(viewer, "[Sélectionner cette faction]", "/f choisir " + group.name());
        }
    }

    static String ranks(Group group, UUID target) {
        GroupMember member = group.members().get(target);
        if (member == null) return "aucun";
        List<String> labels = new ArrayList<>();
        if (group.chiefId().equals(target)) labels.add("Chef");
        member.titles().keySet().stream().sorted().map(group.titles()::get)
                .filter(java.util.Objects::nonNull).map(GroupTitle::label).forEach(labels::add);
        return labels.isEmpty() ? "aucun" : String.join(", ", labels);
    }

    private String population(Group group) {
        return "Membres : " + group.memberCount() + "/" + rules.capacities().get(group.tier())
                + " · adhérents : " + (group.members().size() - group.memberCount());
    }

    private static String chiefName(Group group) { return group.members().get(group.chiefId()).lastKnownName(); }
    private void line(CommandSender viewer, String text) { viewer.sendMessage(Component.text(prefix + text, NamedTextColor.GRAY)); }
    private static void navigation(CommandSender viewer, String label, String command) {
        viewer.sendMessage(Component.text(label, NamedTextColor.AQUA).clickEvent(ClickEvent.runCommand(command)));
    }
}
