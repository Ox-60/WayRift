package fr.wayrift.paper;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

final class GroupHelp {
    private static final List<String> LINES = List.of(
            "/f create <nom> — créer un groupe (saison gratuite uniquement)",
            "/f list — vos groupes et invitations ; /f use <nom> — groupe courant",
            "/f info [nom] — détails ; /f members [page] — membres et adhérents",
            "/f invite <joueur connecté> [membre|adherent] — inviter",
            "/f accept <groupe> ou /f decline <groupe> — répondre à une invitation",
            "/f kick <membre> — exclure un membre selon vos droits",
            "/f role — guide des rôles ; /f roles — liste ; /f membre <joueur> — ses droits",
            "/f role creer <id> [libellé] — créer un rôle vide (chef)",
            "/f role supprimer <id> — supprimer un rôle (chef, sauf membre)",
            "/f role attribuer|retirer <membre> <id> — gérer les rôles du membre",
            "/f permission <role> [page] — consulter ; <role> <droit> activer|desactiver — modifier",
            "/f heir <membre|none> — héritier du chef lors d'un wipe",
            "/f transfer <membre> — transmettre la direction, puis confirmer",
            "/f leave — quitter ; /f dissolve — dissoudre (double confirmation)",
            "/f confirm <code> — valider ; /f cancel — annuler la demande",
            "/f menu — ouvrir le connecteur Ultimate UI, s'il est installé",
            "/f admin status — état du stockage ; /f admin test Ox60 — groupe fictif local (staff)",
            "/f factions [page] — annuaire de toutes les factions",
            "/f joueur <pseudo|UUID> — factions et rangs d'un joueur, même absent"
    );

    static void show(CommandSender sender, int page) {
        int pages = (LINES.size() + 5) / 6;
        if (page < 1 || page > pages) {
            sender.sendMessage(Component.text("Utilisation : /f help 1 à " + pages, NamedTextColor.RED));
            return;
        }
        sender.sendMessage(Component.text("WayRift · Groupes · aide " + page + "/" + pages, NamedTextColor.GOLD));
        LINES.stream().skip((page - 1L) * 6).limit(6).forEach(line -> sender.sendMessage(Component.text(line, NamedTextColor.GRAY)));
        if (page < pages) sender.sendMessage(Component.text("[Page suivante]", NamedTextColor.AQUA)
                .clickEvent(ClickEvent.runCommand("/f help " + (page + 1))));
    }

    private GroupHelp() {}
}
