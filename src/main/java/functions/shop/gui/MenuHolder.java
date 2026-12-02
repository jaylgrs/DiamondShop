package functions.shop.gui;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {

    private final int currentPage;
    private final int totalPages;
    private final String pageKey;
    private final int backSlot;
    private final int nextSlot;
    private final Map<Integer, String> products = new HashMap<>();
    private Inventory inventory;

    public MenuHolder(
        int currentPage,
        int totalPages,
        String pageKey,
        int backSlot,
        int nextSlot
    ) {
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.pageKey = pageKey;
        this.backSlot = backSlot;
        this.nextSlot = nextSlot;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public String getPageKey() {
        return pageKey;
    }

    public int getBackSlot() {
        return backSlot;
    }

    public int getNextSlot() {
        return nextSlot;
    }

    public void addProduct(int slot, String itemId) {
        products.put(slot, itemId);
    }

    public String getProduct(int slot) {
        return products.get(slot);
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
