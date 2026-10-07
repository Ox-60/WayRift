package fr.wayrift.paper;

import fr.wayrift.groups.domain.Group;
import fr.wayrift.groups.domain.GroupException;
import fr.wayrift.groups.domain.GroupMember;
import fr.wayrift.groups.domain.GroupPermission;
import fr.wayrift.groups.domain.GroupTitle;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

final class GroupRolesHelp {
    private final String prefix;

    GroupRolesHelp(String prefix) { this.prefix = prefix; }

    void overview(Player player, Group group) {
        line(player, "Rôles de " + group.name() + " · chef : " + group.members().get(group.chiefId()).lastKnownName());
        line(player, "Créer un rôle vide : /f role creer officier Officier");
        line(player, "Attribuer à un membre du groupe : /f role attribuer Joueur officier");
        line(player, "Définir ses droits : /f permission officier inviter activer");
        line(player, "Voir les rôles : /f roles · Voir un membre : /f membre Joueur");
        line(player, "Les rôles se cumulent ; ils n'héritent pas automatiquement des droits des autres rôles.");
        group.titles().values().stream().sorted(Comparator.comparing(GroupTitle::id)).limit(8).forEach(title -> {
            long count = group.members().values().stream().filter(member -> member.titles().containsKey(title.id())).count();
            player.sendMessage(Component.text(title.label() + " (" + title.id() + ") · " + count + " membre(s) [voir]", NamedTextColor.AQUA)
                    .clickEvent(ClickEvent.runCommand("/f role voir " + title.id())));
        });
        if (group.titles().size() > 8) line(player, "Seuls les 8 premiers rôles sont affichés ici. Liste paginée : /f roles <page>.");
    }

    void title(Player player, Group group, String titleId, int page) {
        GroupTitle title = group.titles().get(titleId);
        if (title == null) throw new GroupException("title-missing", "Rôle introuvable. Utilisez /f roles.");
        GroupPermission[] catalog = GroupPermission.values();
        int pages = (catalog.length + 7) / 8;
        if (page < 1 || page > pages) throw new GroupException("usage", "/f permission " + titleId + " <page de 1 à " + pages + ">");
        line(player, group.name() + " · rôle " + title.label() + " (" + title.id() + ") · droits " + page + "/" + pages);
        line(player, "Les droits territoire/coffre/économie sont préparés ; leurs connecteurs ne sont pas encore actifs.");
        Arrays.stream(catalog).skip((page - 1L) * 8).limit(8).forEach(permission -> {
            boolean enabled = title.permissions().contains(permission);
            String command = "/f permission " + title.id() + " " + permission.key() + (enabled ? " desactiver" : " activer");
            Component entry = Component.text((enabled ? "[OUI] " : "[NON] ") + permission.key(),
                    enabled ? NamedTextColor.GREEN : NamedTextColor.GRAY);
            if (group.allows(player.getUniqueId(), GroupPermission.MANAGE_PERMISSIONS)
                    && group.allows(player.getUniqueId(), permission)) {
                entry = entry.append(Component.text(" [préparer la commande]", NamedTextColor.AQUA)
                        .clickEvent(ClickEvent.suggestCommand(command)));
            }
            player.sendMessage(entry);
        });
        if (page < pages) player.sendMessage(Component.text("[Droits suivants]", NamedTextColor.AQUA)
                .clickEvent(ClickEvent.runCommand("/f permission " + title.id() + " " + (page + 1))));
        line(player, "Attribution : /f role attribuer Joueur " + title.id() + " · Membres : /f role membres " + title.id());
    }

    void member(Player player, Group group, UUID target) {
        GroupMember member = group.members().get(target);
        if (member == null) throw new GroupException("member-missing", "Ce joueur n'est pas membre du groupe.");
        line(player, group.name() + " · " + member.lastKnownName() + (target.equals(group.chiefId()) ? " · CHEF" : ""));
        line(player, "UUID : " + member.playerId());
        line(player, "Rôles : " + member.titles().keySet().stream().sorted().reduce((first, second) -> first + ", " + second).orElse("aucun"));
        line(player, "Droits effectifs : " + Arrays.stream(GroupPermission.values()).filter(permission -> group.allows(target, permission))
                .map(GroupPermission::key).reduce((first, second) -> first + ", " + second).orElse("aucun"));
        line(player, "Attribuer/retirer : /f role attribuer|retirer " + member.playerId() + " <role>");
    }

    private void line(Player player, String message) {
        player.sendMessage(Component.text(prefix + message, NamedTextColor.GRAY));
    }
}
