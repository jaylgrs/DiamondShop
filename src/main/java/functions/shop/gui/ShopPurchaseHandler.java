package functions.shop.gui;
import java.util.Map;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import data.player.Data;
import functions.shop.ShopConfig;
import utils.Language;

public class ShopPurchaseHandler {

    private final ShopConfig shopConfig;
    private final Data data;
    private final Language language;
    private final ShopItemRenderer itemRenderer;
    private final ShopMenu shopMenu;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public ShopPurchaseHandler(
        ShopConfig shopConfig,
        Data data,
        Language language,
        ShopItemRenderer itemRenderer,
        ShopMenu shopMenu
    ) {
        this.shopConfig = shopConfig;
        this.data = data;
        this.language = language;
        this.itemRenderer = itemRenderer;
        this.shopMenu = shopMenu;
    }

    public void purchase(Player player, String pageKey, String itemId, int page) {
        String path = "pages." + pageKey + ".items." + itemId;
        YamlConfiguration shop = shopConfig.getShop();

        ItemStack item = itemRenderer.getShopItem(shop, path);
        double price = shop.getDouble(path + ".price", 0);

        if (item == null || price <= 0 || price > Integer.MAX_VALUE || price != Math.floor(price)) {
            language.send(player, "shop.purchase.invalid-item", Map.of());
            return;
        }

        int diamondPrice = (int) price;
        int balance = data.getDiamonds(player.getUniqueId());

        if (balance < diamondPrice) {
            language.send(player, "shop.purchase.insufficient", Map.of(
                "price", String.valueOf(diamondPrice),
                "balance", String.valueOf(balance)
            ));
            return;
        }

        Inventory temporary = Bukkit.createInventory(null, 36);
        temporary.setStorageContents(player.getInventory().getStorageContents());

        Map<Integer, ItemStack> leftovers = temporary.addItem(item.clone());

        if (!leftovers.isEmpty()) {
            language.send(player, "shop.purchase.inventory-full", Map.of());
            return;
        }

        if (!data.removeDiamondsAndSave(player.getUniqueId(), diamondPrice)) {
            language.send(player, "shop.purchase.save-failed", Map.of());
            return;
        }

        player.getInventory().setStorageContents(temporary.getStorageContents());

        ItemMeta meta = item.getItemMeta();

        String itemName = meta != null && meta.displayName() != null
            ? miniMessage.serialize(meta.displayName())
            : item.getType().name().replace("_", " ");

        language.send(
            player,
            "shop.purchase.success",
            Map.of(
                "item", itemName,
                "price", String.valueOf(diamondPrice)
            )
        );

        shopMenu.open(player, page);
    }
}
