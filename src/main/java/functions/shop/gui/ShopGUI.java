package functions.shop.gui;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import data.player.Data;
import functions.shop.ShopConfig;
import utils.Language;

public class ShopGUI implements Listener {

    private final ShopMenu shopMenu;
    private final ShopPurchaseHandler purchaseHandler;

    public ShopGUI(
        JavaPlugin plugin,
        ShopConfig shopConfig,
        Data data,
        Language language
    ) {
        MiniMessage miniMessage = MiniMessage.miniMessage();
        ShopItemRenderer itemRenderer = new ShopItemRenderer(plugin, miniMessage);

        this.shopMenu = new ShopMenu(
            plugin,
            shopConfig,
            itemRenderer,
            miniMessage
        );

        this.purchaseHandler = new ShopPurchaseHandler(
            shopConfig,
            data,
            language,
            itemRenderer,
            shopMenu
        );

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void open(Player player) {
        shopMenu.open(player);
    }

    public void open(Player player, int page) {
        shopMenu.open(player, page);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();

        if (!(topInventory.getHolder() instanceof MenuHolder holder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= topInventory.getSize()) {
            return;
        }

        if (slot == holder.getNextSlot()) {
            shopMenu.open(player, holder.getCurrentPage() + 1);
            return;
        }

        if (slot == holder.getBackSlot()) {
            shopMenu.open(player, holder.getCurrentPage() - 1);
            return;
        }

        String itemId = holder.getProduct(slot);

        if (itemId != null) {
            purchaseHandler.purchase(
                player,
                holder.getPageKey(),
                itemId,
                holder.getCurrentPage()
            );
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}
