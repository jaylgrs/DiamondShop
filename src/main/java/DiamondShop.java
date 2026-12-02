import data.player.Data;
import functions.player.PlaytimeTracker;
import functions.diamond.DiamondConverter;
import functions.command.DiamondCommand;
import functions.command.DiamondTabCompleter;
import functions.placeholder.DiamondExpansion;
import functions.shop.ShopConfig;
import functions.shop.gui.ShopGUI;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import utils.Language;

public class DiamondShop extends JavaPlugin {

    private Data playerData;
    private PlaytimeTracker playtimeTracker;
    private DiamondConverter diamondConverter;
    private Language language;
    private ShopConfig shopConfig;
    private ShopGUI shopGUI;

    @Override
    public void onEnable() {
        language = new Language(this);
        playerData = new Data(this);
        playtimeTracker = new PlaytimeTracker(this, playerData);
        diamondConverter = new DiamondConverter(playerData, playtimeTracker);
        shopConfig = new ShopConfig(this);
        shopGUI = new ShopGUI(this, shopConfig, playerData, language);

        PluginCommand diamondCommand = getCommand("diamond");

        if (diamondCommand == null) {
            throw new IllegalStateException(
                "The diamond command is missing from plugin.yml!"
            );
        }

        DiamondCommand executor = new DiamondCommand(
            this,
            playerData,
            diamondConverter,
            language,
            shopGUI,
            shopConfig
        );

        diamondCommand.setExecutor(executor);
        diamondCommand.setTabCompleter(new DiamondTabCompleter(shopConfig));

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DiamondExpansion(playerData, playtimeTracker).register();
            getLogger().info("PlaceholderAPI expansion registered!");
        }

        getLogger().info("DiamondShop has been enabled!");
    }

    @Override
    public void onDisable() {
        if (playtimeTracker != null) {
            playtimeTracker.saveAllSessions();
        }

        getLogger().info("DiamondShop has been disabled!");
    }
}
