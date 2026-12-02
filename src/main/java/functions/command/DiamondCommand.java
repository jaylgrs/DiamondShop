package functions.command;
import data.player.Data;
import functions.diamond.DiamondConverter;
import functions.shop.ShopConfig;
import functions.shop.gui.ShopGUI;
import java.util.Locale;
import java.util.Map;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import utils.Language;

public class DiamondCommand implements CommandExecutor {

    private final Data data;
    private final Language language;
    private final ShopGUI shopGUI;

    private final BalanceCommand balanceCommand;
    private final ConvertCommand convertCommand;
    private final ItemCommand itemCommand;
    private final ReloadCommand reloadCommand;

    public DiamondCommand(
        JavaPlugin plugin,
        Data data,
        DiamondConverter converter,
        Language language,
        ShopGUI shopGUI,
        ShopConfig shopConfig
    ) {
        this.data = data;
        this.language = language;
        this.shopGUI = shopGUI;

        this.balanceCommand = new BalanceCommand(data, language);
        this.convertCommand = new ConvertCommand(converter, language);
        this.itemCommand = new ItemCommand(shopConfig);
        this.reloadCommand = new ReloadCommand(plugin, shopConfig, language);
    }

    @Override
    public boolean onCommand(
        CommandSender sender,
        Command command,
        String label,
        String[] args
    ) {
        if (args.length >= 1 && args[0].equalsIgnoreCase("balance")) {
            balanceCommand.execute(sender, args);
            return true;
        }

        if (!(sender instanceof Player player)) {
            language.send(sender, "commands.diamond.player-only", Map.of());
            return true;
        }

        if (args.length == 0) {
            language.send(player, "commands.diamond.balance", Map.of(
                "diamonds", String.valueOf(data.getDiamonds(player.getUniqueId()))
            ));

            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "shop" -> {
                if (args.length == 1) {
                    shopGUI.open(player);
                } else {
                    sendHelp(player);
                }
            }

            case "convert" -> convertCommand.execute(player, args);

            case "item" -> itemCommand.execute(player, args);

            case "reload" -> {
                if (args.length == 1) {
                    reloadCommand.execute(player);
                } else {
                    sendHelp(player);
                }
            }

            default -> sendHelp(player);
        }

        return true;
    }

    private void sendHelp(Player player) {
        language.send(player, "commands.diamond.help", Map.of());
    }
}
