package functions.shop.gui;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopItemRenderer {

    private final JavaPlugin plugin;
    private final MiniMessage miniMessage;

    public ShopItemRenderer(JavaPlugin plugin, MiniMessage miniMessage) {
        this.plugin = plugin;
        this.miniMessage = miniMessage;
    }

    ItemStack getShopItem(YamlConfiguration shop, String path) {
        ItemStack item = shop.getItemStack(path + ".item");

        if (item != null) {
            item = item.clone();

            if (item.getAmount() < 1 || item.getAmount() > item.getMaxStackSize()) {
                plugin.getLogger().warning("Invalid item amount at: " + path);
                return null;
            }

            return item;
        }

        String materialName = shop.getString(path + ".material", "STONE");
        Material material = Material.matchMaterial(materialName);

        if (material == null) {
            plugin.getLogger().warning("Invalid material: " + materialName);
            return null;
        }

        int amount = shop.getInt(path + ".amount", 1);

        if (amount < 1 || amount > material.getMaxStackSize()) {
            plugin.getLogger().warning("Invalid item amount at: " + path);
            return null;
        }

        return new ItemStack(material, amount);
    }

    void displayFiller(Inventory inventory, YamlConfiguration gui) {
        if (!gui.getBoolean("filler.enabled", false)) {
            return;
        }

        String materialName = gui.getString("filler.material", "BLACK_STAINED_GLASS_PANE");
        Material material = Material.matchMaterial(materialName);

        if (material == null) {
            plugin.getLogger().warning("Invalid filler material: " + materialName);
            return;
        }

        ItemStack filler = new ItemStack(material);
        ItemMeta meta = filler.getItemMeta();

        if (meta != null) {
            String name = gui.getString("filler.name", " ");
            meta.displayName(miniMessage.deserialize(name));
            filler.setItemMeta(meta);
        }

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler.clone());
        }
    }

    void displayItems(
        Inventory inventory,
        YamlConfiguration shop,
        YamlConfiguration gui,
        String pageKey,
        MenuHolder holder
    ) {
        ConfigurationSection items = shop.getConfigurationSection("pages." + pageKey + ".items");

        if (items == null) {
            return;
        }

        Set<Integer> usedSlots = new HashSet<>();

        for (String itemId : items.getKeys(false)) {
            String path = "pages." + pageKey + ".items." + itemId;
            int slot = shop.getInt(path + ".slot", -1);

            if (slot < 0 || slot >= inventory.getSize()) {
                plugin.getLogger().warning("Invalid shop slot for item: " + itemId);
                continue;
            }

            if (slot == holder.getBackSlot() || slot == holder.getNextSlot()) {
                plugin.getLogger().warning("Shop item conflicts with navigation slot: " + itemId);
                continue;
            }

            double priceValue = shop.getDouble(path + ".price", 0);

            if (!Double.isFinite(priceValue)
                || priceValue <= 0
                || priceValue > Integer.MAX_VALUE
                || priceValue != Math.floor(priceValue)) {
                plugin.getLogger().warning("Invalid shop price for item: " + itemId);
                continue;
            }

            ItemStack item = getShopItem(shop, path);

            if (item == null) {
                continue;
            }

            if (!usedSlots.add(slot)) {
                plugin.getLogger().warning("Duplicate shop slot for item: " + itemId);
                continue;
            }

            int price = (int) priceValue;
            ItemStack displayItem = item.clone();
            ItemMeta meta = displayItem.getItemMeta();

            if (meta != null) {
                List<String> lore = gui.getStringList("item-display.lore");

                if (!lore.isEmpty()) {
                    List<Component> formattedLore = new ArrayList<>();

                    for (String line : lore) {
                        formattedLore.add(miniMessage.deserialize(
                            line.replace("%price%", String.valueOf(price))
                        ));
                    }

                    meta.lore(formattedLore);
                }

                displayItem.setItemMeta(meta);
            }

            inventory.setItem(slot, displayItem);
            holder.addProduct(slot, itemId);
        }
    }

    void displayNavigation(Inventory inventory, YamlConfiguration gui, MenuHolder holder) {
        if (holder.getCurrentPage() > 0 && holder.getBackSlot() >= 0) {
            displayNavigationButton(inventory, gui, "back", holder.getBackSlot());
        }

        if (holder.getCurrentPage() < holder.getTotalPages() - 1 && holder.getNextSlot() >= 0) {
            displayNavigationButton(inventory, gui, "next", holder.getNextSlot());
        }
    }

    private void displayNavigationButton(
        Inventory inventory,
        YamlConfiguration gui,
        String button,
        int slot
    ) {
        String path = "navigation." + button;
        String materialName = gui.getString(path + ".material", "ARROW");
        Material material = Material.matchMaterial(materialName);

        if (material == null) {
            plugin.getLogger().warning("Invalid navigation material: " + materialName);
            return;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            String name = gui.getString(path + ".name", "");
            meta.displayName(miniMessage.deserialize(name));

            List<String> lore = gui.getStringList(path + ".lore");

            if (!lore.isEmpty()) {
                List<Component> formattedLore = new ArrayList<>();

                for (String line : lore) {
                    formattedLore.add(miniMessage.deserialize(line));
                }

                meta.lore(formattedLore);
            }

            item.setItemMeta(meta);
        }

        inventory.setItem(slot, item);
    }
}
