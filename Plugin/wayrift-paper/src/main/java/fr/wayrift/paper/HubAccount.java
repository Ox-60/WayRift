package fr.wayrift.paper;

import fr.wayrift.paper.api.GroupsApi;
import fr.wayrift.paper.api.SkinWardrobe;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

final class HubAccount implements CommandExecutor {
    private final WayRiftPlugin plugin;
    private final ComaHub hub;
    private final GroupsApi groups;
    private final HubSkinDraw draws;

    HubAccount(WayRiftPlugin plugin, ComaHub hub, GroupsApi groups, HubSkinDraw draws) {
        this.plugin = plugin;
        this.hub = hub;
        this.groups = groups;
        this.draws = draws;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!(sender instanceof Player player) || !hub.contains(player.getLocation())) {
            sender.sendMessage("Le compte WayRift est accessible depuis le hub.");
            return true;
        }
        if (arguments.length == 0) {
            player.sendMessage("Ton compte WayRift · " + player.getName());
            showLink(player, "Personnage RP", "/wayrift:personnage");
            showLink(player, "Prestige", "/wayrift:hubcompte prestige");
            showLink(player, "Héritage", "/wayrift:hubcompte heritage");
            showLink(player, "Skins", "/wayrift:hubcompte skins");
            showLink(player, "Tirer un skin", "/wayrift:hubcompte tirage");
        } else if (arguments.length == 1) {
            switch (arguments[0]) {
                case "prestige" -> player.sendMessage("Prestige : disponible à partir de la V3.");
                case "heritage" -> showInheritance(player);
                case "skins" -> showSkins(player);
                case "tirage" -> draws.quote(player);
                default -> player.sendMessage("Ouvre la navigation avec /hubcompte.");
            }
        } else if (arguments.length == 2 && arguments[0].equals("tirer")) {
            draws.draw(player, arguments[1]);
        } else if (arguments.length == 2 && arguments[0].equals("collection")) {
            draws.equip(player, arguments[1]);
        } else if (arguments.length == 2 && arguments[0].equals("equiper") && validSkinId(arguments[1])) {
            var wardrobe = plugin.getServer().getServicesManager().load(SkinWardrobe.class);
            if (wardrobe == null) player.sendMessage("La garde-robe WayRift est indisponible.");
            else if (wardrobe.equip(player, arguments[1])) player.sendMessage("Skin équipé.");
            else player.sendMessage("Ce skin n’est plus disponible pour ton compte.");
        }
        return true;
    }

    private void showInheritance(Player player) {
        player.sendMessage("Héritage personnel : disponible avec le mariage en V3.");
        if (!groups.ready()) {
            player.sendMessage("Héritage de groupe temporairement indisponible.");
            return;
        }
        var account = player.getUniqueId();
        boolean found = false;
        for (var group : groups.memberships(account)) {
            if (account.equals(group.chiefId())) {
                var heir = group.heirId() == null ? null : group.members().get(group.heirId());
                player.sendMessage(group.name() + " · " + (heir == null ? "Aucun héritier désigné." : "Héritier désigné : " + heir.lastKnownName()));
                found = true;
            } else if (account.equals(group.heirId())) {
                player.sendMessage(group.name() + " · Tu es l’héritier désigné de la direction.");
                found = true;
            }
        }
        if (!found) player.sendMessage("Aucun héritage de groupe à afficher.");
    }

    private void showSkins(Player player) {
        draws.showOwned(player);
        var wardrobe = plugin.getServer().getServicesManager().load(SkinWardrobe.class);
        if (wardrobe == null) {
            player.sendMessage("La garde-robe WayRift n’est pas encore raccordée.");
            return;
        }
        var skins = wardrobe.available(player.getUniqueId());
        if (skins.isEmpty()) player.sendMessage("Aucun skin disponible pour ton compte.");
        for (var skin : skins) {
            if (skin.equipped()) player.sendMessage(skin.label() + " · équipé");
            else if (validSkinId(skin.id())) showLink(player, "Équiper " + skin.label(), "/wayrift:hubcompte equiper " + skin.id());
        }
    }

    private static boolean validSkinId(String id) { return id.matches("[a-zA-Z0-9_:-]{1,64}"); }

    private static void showLink(Player player, String label, String action) {
        player.sendMessage(OfflineBodies.choice("[" + label + "]", action));
    }
}
