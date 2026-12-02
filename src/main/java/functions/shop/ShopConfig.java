package functions.shop;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopConfig {

    private final JavaPlugin plugin;
    private File shopFile;
    private File guiFile;
    private YamlConfiguration shop;
    private YamlConfiguration gui;

    public ShopConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        File shopFolder = new File(plugin.getDataFolder(), "Shop");
        File guiFolder = new File(shopFolder, "GUI");

        if (!shopFolder.exists() && !shopFolder.mkdirs()) {
            throw new IllegalStateException("Failed to create Shop folder.");
        }

        if (!shopFolder.isDirectory()) {
            throw new IllegalStateException("Shop path is not a directory.");
        }

        if (!guiFolder.exists() && !guiFolder.mkdirs()) {
            throw new IllegalStateException("Failed to create Shop/GUI folder.");
        }

        if (!guiFolder.isDirectory()) {
            throw new IllegalStateException("Shop/GUI path is not a directory.");
        }

        File newShopFile = new File(shopFolder, "shop.yml");
        File newGUIFile = new File(guiFolder, "gui.yml");

        if (!newShopFile.exists()) {
            plugin.saveResource("Shop/shop.yml", false);
        }

        if (!newGUIFile.exists()) {
            plugin.saveResource("Shop/GUI/gui.yml", false);
        }

        YamlConfiguration newShop = loadFile(newShopFile);
        YamlConfiguration newGUI = loadFile(newGUIFile);

        shopFile = newShopFile;
        guiFile = newGUIFile;
        shop = newShop;
        gui = newGUI;

        plugin.getLogger().info("Shop configurations loaded successfully!");
    }

    private YamlConfiguration loadFile(File file) {
        YamlConfiguration configuration = new YamlConfiguration();

        try {
            configuration.load(file);
        } catch (IOException | InvalidConfigurationException exception) {
            throw new IllegalStateException(
                "Failed to load " + file.getName() + ": " + exception.getMessage(),
                exception
            );
        }

        return configuration;
    }

    public boolean saveShop() {
        return save(shop, shopFile);
    }

    public boolean saveGUI() {
        return save(gui, guiFile);
    }

    private boolean save(YamlConfiguration configuration, File file) {
        File temporaryFile = new File(file.getParentFile(), file.getName() + ".tmp");

        try {
            configuration.save(temporaryFile);

            try {
                Files.move(
                    temporaryFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                    temporaryFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;
        } catch (IOException exception) {
            plugin.getLogger().log(
                Level.SEVERE,
                "Failed to save " + file.getName() + ": " + exception.getMessage(),
                exception
            );

            return false;
        } finally {
            try {
                Files.deleteIfExists(temporaryFile.toPath());
            } catch (IOException exception) {
                plugin.getLogger().warning(
                    "Failed to delete temporary configuration file "
                    + temporaryFile.getName() + ": " + exception.getMessage()
                );
            }
        }
    }

    public YamlConfiguration getShop() {
        return shop;
    }

    public YamlConfiguration getGUI() {
        return gui;
    }

    public void reload() {
        load();
    }
}
