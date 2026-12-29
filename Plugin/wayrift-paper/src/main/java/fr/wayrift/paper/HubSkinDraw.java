package fr.wayrift.paper;

import fr.wayrift.cosmetics.SkinDraws;
import fr.wayrift.cosmetics.SkinDraws.Rarity;
import fr.wayrift.cosmetics.SkinDraws.Skin;
import fr.wayrift.paper.api.SkinWardrobe;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

final class HubSkinDraw {
    private record Quote(UUID token, Instant expires, List<Skin> remaining) {}

    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final ComaHub hub;
    private final SkinDraws store;
    private final Clock clock;
    private final List<Skin> catalogue;
    private final Map<String, Integer> sources = new HashMap<>();
    private final Map<UUID, Quote> quotes = new HashMap<>();

    HubSkinDraw(WayRiftPlugin plugin, PlayerIdentity identity, ComaHub hub, SkinDraws store, Clock clock) {
        this.plugin = plugin;
        this.identity = identity;
        this.hub = hub;
        this.store = store;
        this.clock = clock;
        var skins = plugin.getConfig().getConfigurationSection("skin-draw.catalogue");
        var entries = new ArrayList<Skin>();
        if (skins != null) for (String id : skins.getKeys(false)) {
            String texture = skins.getString(id + ".texture", id);
            if (!safe(id) || !safe(texture)) throw new IllegalArgumentException("Identifiant de skin invalide : " + id);
            entries.add(new Skin(id, skins.getString(id + ".label", id),
                    Rarity.valueOf(skins.getString(id + ".rarity", "").toUpperCase(Locale.ROOT)), texture));
        }
        if (entries.stream().map(Skin::texture).distinct().count() != entries.size()) {
            throw new IllegalArgumentException("Deux entrées du catalogue de skins partagent le même identifiant de texture.");
        }
        catalogue = List.copyOf(entries);
        var configured = plugin.getConfig().getConfigurationSection("skin-draw.key-sources");
        if (configured != null) for (String id : configured.getKeys(false)) {
            int amount = configured.getInt(id);
            if (!safe(id) || amount < 1 || amount > 10000) throw new IllegalArgumentException("Source de clés invalide : " + id);
            sources.put(id, amount);
        }
    }

    private static boolean safe(String id) { return id.matches("[a-z0-9_-]{1,64}"); }

    boolean grant(CommandSender sender, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) || args.length != 2 || !sources.containsKey(args[0])) {
            sender.sendMessage("Console : /cle-skin <source configurée> <UUID Minecraft ou joueur connecté>");
            return true;
        }
        UUID account;
        var online = plugin.getServer().getPlayerExact(args[1]);
        try { account = online == null ? UUID.fromString(args[1]) : online.getUniqueId(); }
        catch (IllegalArgumentException error) { sender.sendMessage("Compte Minecraft introuvable."); return true; }
        identity.query(() -> store.grant(account, sources.get(args[0]))).whenComplete((total, error) -> plugin.onMain(() ->
                sender.sendMessage(error == null ? "Clés de skin créditées. Solde : " + total : PlayerIdentity.UNAVAILABLE)));
        return true;
    }

    void quote(Player player) {
        var account = player.getUniqueId();
        var eligible = eligible(player);
        quotes.remove(account);
        read(player, () -> store.preview(account, eligible), state -> {
            player.sendMessage("Clés de skin : " + state.keys());
            if (state.remaining().isEmpty()) {
                player.sendMessage("Aucun nouveau skin à tirer. Tes clés sont conservées.");
                return;
            }
            int total = SkinDraws.totalWeight(state.remaining());
            for (Rarity rarity : Rarity.values()) {
                var matching = state.remaining().stream().filter(skin -> skin.rarity() == rarity).toList();
                if (matching.isEmpty()) continue;
                double chance = 100.0 * rarity.weight / total / matching.size();
                for (Skin skin : matching) player.sendMessage(String.format(Locale.FRANCE, "%s · %.2f %%", skin.label(), chance));
            }
            if (state.keys() < 1) return;
            quotes.values().removeIf(quote -> !clock.instant().isBefore(quote.expires()));
            var quote = new Quote(UUID.randomUUID(), clock.instant().plusSeconds(60), state.remaining());
            quotes.put(account, quote);
            player.sendMessage(OfflineBodies.choice("[Confirmer le tirage · 1 clé]", "/wayrift:hubcompte tirer " + quote.token()));
        });
    }

    void draw(Player player, String token) {
        UUID account = player.getUniqueId();
        Quote quote = quotes.get(account);
        if (quote == null || !quote.token().toString().equals(token) || !clock.instant().isBefore(quote.expires())) {
            player.sendMessage("Ce tirage a expiré. Ouvre un nouvel aperçu.");
            return;
        }
        quotes.remove(account);
        var eligible = eligible(player);
        read(player, () -> store.draw(account, eligible, quote.remaining()), skin -> {
            player.sendMessage("Skin obtenu : " + skin.label());
            player.sendMessage(OfflineBodies.choice("[Voir ma garde-robe]", "/wayrift:hubcompte skins"));
        });
    }

    private List<Skin> eligible(Player player) {
        var wardrobe = plugin.getServer().getServicesManager().load(SkinWardrobe.class);
        if (wardrobe == null) return catalogue;
        var owned = wardrobe.available(player.getUniqueId()).stream().map(SkinWardrobe.Skin::id).toList();
        return catalogue.stream().filter(skin -> !owned.contains(skin.id())).toList();
    }

    void showOwned(Player player) {
        read(player, () -> store.preview(player.getUniqueId(), catalogue), state -> {
            for (var skin : catalogue) {
                if (state.owned().contains(skin.id())) player.sendMessage(OfflineBodies.choice(
                        "[Équiper " + skin.label() + "]", "/wayrift:hubcompte collection " + skin.id()));
            }
        });
    }

    void equip(Player player, String id) {
        UUID account = player.getUniqueId();
        read(player, () -> store.preview(account, catalogue), state -> {
            var skin = catalogue.stream().filter(entry -> entry.id().equals(id)).findFirst().orElse(null);
            if (skin == null || !state.owned().contains(id)) {
                player.sendMessage("Ce skin n’est pas dans ta collection.");
                return;
            }
            var server = plugin.getServer();
            if (!server.getPluginManager().isPluginEnabled("SkinsRestorer")
                    || !server.dispatchCommand(server.getConsoleSender(), "skinsrestorer:skin set " + skin.texture() + " " + account)) {
                player.sendMessage("L’application du skin est indisponible. Le skin reste dans ta collection.");
            }
        });
    }

    private <T> void read(Player player, java.util.concurrent.Callable<T> operation, java.util.function.Consumer<T> result) {
        identity.query(operation).whenComplete((value, error) -> plugin.onMain(() -> {
            if (!player.isOnline() || !hub.contains(player.getLocation())) return;
            if (error == null) result.accept(value);
            else player.sendMessage(error instanceof IllegalStateException ? error.getMessage() : PlayerIdentity.UNAVAILABLE);
        }));
    }
}
