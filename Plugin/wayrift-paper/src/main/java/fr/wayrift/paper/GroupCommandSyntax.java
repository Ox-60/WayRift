package fr.wayrift.paper;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

final class GroupCommandSyntax {
    private static final Map<String, String> ACTIONS = Map.ofEntries(
            Map.entry("aide", "help"), Map.entry("creer", "create"), Map.entry("liste", "list"),
            Map.entry("joueur", "player"), Map.entry("annuaire", "factions"), Map.entry("faction", "info"),
            Map.entry("choisir", "use"), Map.entry("membres", "members"), Map.entry("membre", "member"),
            Map.entry("inviter", "invite"), Map.entry("accepter", "accept"), Map.entry("refuser", "decline"),
            Map.entry("exclure", "kick"), Map.entry("roles", "titles"), Map.entry("titres", "titles"),
            Map.entry("role", "title"), Map.entry("titre", "title"), Map.entry("droits", "permissions"),
            Map.entry("droit", "permission"), Map.entry("heritier", "heir"), Map.entry("transferer", "transfer"),
            Map.entry("quitter", "leave"), Map.entry("dissoudre", "dissolve"),
            Map.entry("confirmer", "confirm"), Map.entry("annuler", "cancel"));
    private static final Map<String, String> TITLE_ACTIONS = Map.ofEntries(
            Map.entry("creer", "create"), Map.entry("supprimer", "delete"), Map.entry("attribuer", "give"),
            Map.entry("retirer", "take"), Map.entry("voir", "show"), Map.entry("membres", "members"));

    static String[] normalize(String[] original) {
        String[] args = Arrays.copyOf(original, original.length);
        if (args.length == 0) return args;
        args[0] = ACTIONS.getOrDefault(key(args[0]), key(args[0]));
        if (args[0].equals("title") && args.length > 1) {
            args[1] = TITLE_ACTIONS.getOrDefault(key(args[1]), key(args[1]));
        }
        if (args[0].equals("permission") && args.length == 4) {
            args[3] = switch (key(args[3])) {
                case "activer", "oui", "on" -> "on";
                case "desactiver", "non", "off" -> "off";
                default -> args[3];
            };
        }
        if (args[0].equals("admin") && args.length > 1 && key(args[1]).equals("statut")) args[1] = "status";
        return args;
    }

    private static String key(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    private GroupCommandSyntax() {}
}
