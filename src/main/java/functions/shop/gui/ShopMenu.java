package functions.shop.gui;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import functions.shop.ShopConfig;

public class ShopMenu {

    private final JavaPlugin plugin;
    private final ShopConfig shopConfig;
    private final ShopItemRenderer itemRenderer;
    private final MiniMessage miniMessage;

    public ShopMenu(
        JavaPlugin plugin,
        ShopConfig shopConfig,
        ShopItemRenderer itemRenderer,
        MiniMessage miniMessage
    ) {
        this.plugin = plugin;
        this.shopConfig = shopConfig;
        this.itemRenderer = itemRenderer;
        this.miniMessage = miniMessage;
    }

    public void open(Player player) {
        open(player, 0);
    }

    public void open(Player player, int requestedPage) {
        YamlConfiguration gui = shopConfig.getGUI();
        YamlConfiguration shop = shopConfig.getShop();

        int size = gui.getInt("size", 27);

        if (size < 9 || size > 54 || size % 9 != 0) {
            plugin.getLogger().warning("Invalid shop GUI size. Using 27 slots.");
            size = 27;
        }

        String title = gui.getString("title", "<green>Diamond Shop</green>");
        ConfigurationSection pages = shop.getConfigurationSection("pages");

        if (pages == null || pages.getKeys(false).isEmpty()) {
            plugin.getLogger().warning("No shop pages found in shop.yml.");
            return;
        }

        List<String> pageKeys = new ArrayList<>(pages.getKeys(false));
        sortPages(pageKeys);

        int currentPage = Math.max(0, Math.min(requestedPage, pageKeys.size() - 1));
        String pageKey = pageKeys.get(currentPage);

        int backSlot = getNavigationSlot(gui, "back", size);
        int nextSlot = getNavigationSlot(gui, "next", size);

        if (backSlot != -1 && backSlot == nextSlot) {
            plugin.getLogger().warning(
                "Shop navigation buttons use the same slot. Both buttons have been disabled."
            );

            backSlot = -1;
            nextSlot = -1;
        }

        MenuHolder holder = new MenuHolder(
            currentPage,
            pageKeys.size(),
            pageKey,
            backSlot,
            nextSlot
        );

        Inventory inventory = Bukkit.createInventory(
            holder,
            size,
            miniMessage.deserialize(title)
        );

        holder.setInventory(inventory);

        itemRenderer.displayFiller(inventory, gui);
        itemRenderer.displayItems(inventory, shop, gui, pageKey, holder);
        itemRenderer.displayNavigation(inventory, gui, holder);

        player.openInventory(inventory);
    }

    private void sortPages(List<String> pageKeys) {
        pageKeys.sort((first, second) -> {
            BigInteger firstNumber = getPageNumber(first);
            BigInteger secondNumber = getPageNumber(second);

            if (firstNumber != null && secondNumber != null) {
                return firstNumber.compareTo(secondNumber);
            }

            if (firstNumber != null) {
                return -1;
            }

            if (secondNumber != null) {
                return 1;
            }

            int comparison = first.compareToIgnoreCase(second);

            if (comparison != 0) {
                return comparison;
            }

            return first.compareTo(second);
        });
    }

    private BigInteger getPageNumber(String pageKey) {
        if (!pageKey.matches("(?i)page[0-9]+")) {
            return null;
        }

        return new BigInteger(pageKey.substring(4));
    }

    private int getNavigationSlot(YamlConfiguration gui, String button, int size) {
        String path = "navigation." + button;

        if (!gui.getBoolean(path + ".enabled", true)) {
            return -1;
        }

        int slot = gui.getInt(path + ".slot", -1);

        if (slot < 0 || slot >= size) {
            return -1;
        }

        return slot;
    }
}
