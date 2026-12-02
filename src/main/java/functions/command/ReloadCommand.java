package functions.command;
import functions.shop.ShopConfig;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import utils.Language;

public class ReloadCommand {

    private final JavaPlugin plugin;
    private final ShopConfig shopConfig;
    private final Language language;

    public ReloadCommand(JavaPlugin plugin, ShopConfig shopConfig, Language language) {
        this.plugin = plugin;
        this.shopConfig = shopConfig;
        this.language = language;
    }

    public void execute(Player player) {
        if (!player.isOp()) {
            player.sendMessage("§cYou do not have permission to use this command.");
            return;
        }

        try {
            shopConfig.reload();
            language.load();

            player.sendMessage("§aDiamondShop configurations reloaded successfully!");
        } catch (Exception exception) {
            player.sendMessage("§cFailed to reload DiamondShop configurations.");

            plugin.getLogger().log(
                java.util.logging.Level.SEVERE,
                "Configuration reload error",
                exception
            );
        }
    }
}
