package functions.command;
import functions.shop.ShopConfig;
import java.util.List;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemCommand {

    private final ShopConfig shopConfig;

    public ItemCommand(ShopConfig shopConfig) {
        this.shopConfig = shopConfig;
    }

    public void execute(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage("§cYou do not have permission to use this command.");
            return;
        }

        if (args.length < 2
            || !args[1].equalsIgnoreCase("add")
            || (args.length != 2 && args.length != 4)) {
            player.sendMessage("§cUsage: /diamond item add [page] [slot]");
            return;
        }

        ItemStack heldItem = player.getInventory().getItemInMainHand();

        if (heldItem.getType() == Material.AIR) {
            player.sendMessage("§cYou must hold an item in your main hand.");
            return;
        }

        YamlConfiguration shop = shopConfig.getShop();
        YamlConfiguration gui = shopConfig.getGUI();

        String pageKey;
        int slot;

        if (args.length == 4) {
            pageKey = args[2];

            if (!pageKey.matches("[a-zA-Z0-9_-]+")) {
                player.sendMessage("§cInvalid page name.");
                return;
            }

            try {
                slot = Integer.parseInt(args[3]);
            } catch (NumberFormatException exception) {
                player.sendMessage("§cSlot must be a valid number.");
                return;
            }
        } else {
            String[] placement = findAutomaticPlacement(shop, gui);

            if (placement == null) {
                player.sendMessage("§cNo valid product slots are configured in gui.yml.");
                return;
            }

            pageKey = placement[0];
            slot = Integer.parseInt(placement[1]);
        }

        int size = gui.getInt("size", 27);

        if (size < 9 || size > 54 || size % 9 != 0) {
            size = 27;
        }

        if (slot < 0 || slot >= size) {
            player.sendMessage("§cSlot must be between 0 and " + (size - 1) + ".");
            return;
        }

        if (isNavigationSlot(gui, slot)) {
            player.sendMessage("§cThat slot is reserved for a navigation button.");
            return;
        }

        String pagePath = "pages." + pageKey + ".items";
        ConfigurationSection products = shop.getConfigurationSection(pagePath);

        if (products != null) {
            for (String existingId : products.getKeys(false)) {
                if (products.getInt(existingId + ".slot", -1) == slot) {
                    player.sendMessage("§cThat slot is already occupied in " + pageKey + ".");
                    return;
                }
            }
        }

        String baseId = heldItem.getType().name().toLowerCase(Locale.ROOT);
        String itemId = baseId;
        int number = 1;

        while (shop.contains(pagePath + "." + itemId)) {
            number++;
            itemId = baseId + "_" + number;
        }

        String path = pagePath + "." + itemId;

        shop.set(path + ".slot", slot);
        shop.set(path + ".price", 0);
        shop.set(path + ".item", heldItem.clone());
        shop.set(path + ".material", heldItem.getType().name());
        shop.set(path + ".amount", heldItem.getAmount());

        if (!shopConfig.saveShop()) {
            shop.set(path, null);
            player.sendMessage("§cFailed to save the item. No item was added.");
            return;
        }

        player.sendMessage("§aItem successfully added to the Diamond Shop!");
        player.sendMessage("§7Page: §f" + pageKey);
        player.sendMessage("§7ID: §f" + itemId);
        player.sendMessage("§7Slot: §f" + slot);
        player.sendMessage("§7Material: §f" + heldItem.getType().name());
        player.sendMessage("§7Amount: §f" + heldItem.getAmount());
        player.sendMessage("§7Price: §f0 Diamonds §8(Edit in Shop/shop.yml)");
    }

    private String[] findAutomaticPlacement(
        YamlConfiguration shop,
        YamlConfiguration gui
    ) {
        int size = getInventorySize(gui);

        for (int pageNumber = 1; pageNumber <= 10000; pageNumber++) {
            String pageKey = "page" + pageNumber;
            int slot = findAvailableSlot(shop, gui, pageKey, size);

            if (slot != -1) {
                return new String[] {pageKey, String.valueOf(slot)};
            }
        }

        return null;
    }

    private int findAvailableSlot(
        YamlConfiguration shop,
        YamlConfiguration gui,
        String pageKey,
        int size
    ) {
        List<Integer> productSlots = gui.getIntegerList("product-slots");

        if (productSlots.isEmpty()) {
            productSlots = List.of(
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25
            );
        }

        String pagePath = "pages." + pageKey + ".items";
        ConfigurationSection products = shop.getConfigurationSection(pagePath);

        for (int slot : productSlots) {
            if (slot < 0 || slot >= size || isNavigationSlot(gui, slot)) {
                continue;
            }

            boolean occupied = false;

            if (products != null) {
                for (String itemId : products.getKeys(false)) {
                    if (products.getInt(itemId + ".slot", -1) == slot) {
                        occupied = true;
                        break;
                    }
                }
            }

            if (!occupied) {
                return slot;
            }
        }

        return -1;
    }

    private boolean isNavigationSlot(YamlConfiguration gui, int slot) {
        for (String button : List.of("back", "next")) {
            String path = "navigation." + button;

            if (gui.getBoolean(path + ".enabled", true)
                && gui.getInt(path + ".slot", -1) == slot) {
                return true;
            }
        }

        return false;
    }

    private int getInventorySize(YamlConfiguration gui) {
        int size = gui.getInt("size", 27);

        if (size < 9 || size > 54 || size % 9 != 0) {
            return 27;
        }

        return size;
    }
}
