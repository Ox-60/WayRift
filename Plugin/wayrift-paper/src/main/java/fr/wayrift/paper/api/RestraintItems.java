package fr.wayrift.paper.api;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class RestraintItems {
    public enum Tool {
        CUFFS(Material.IRON_CHAIN, "Menottes"),
        HOOD(Material.LEATHER_HELMET, "Cagoule"),
        KEY(Material.TRIPWIRE_HOOK, "Clé d’entrave");

        private final Material material;
        private final String label;

        Tool(Material material, String label) {
            this.material = material;
            this.label = label;
        }
    }

    private final NamespacedKey key;

    public RestraintItems(Plugin plugin) { key = new NamespacedKey(plugin, "restraint_tool"); }

    public ItemStack create(Tool tool) {
        ItemStack item = new ItemStack(tool.material);
        item.editMeta(meta -> {
            meta.itemName(Component.text(tool.label));
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, tool.name());
        });
        return item;
    }

    public Tool identify(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String value = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (value == null) return null;
        try {
            Tool tool = Tool.valueOf(value);
            return item.getType() == tool.material ? tool : null;
        } catch (IllegalArgumentException error) { return null; }
    }
}
