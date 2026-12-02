package functions.command;
import functions.shop.ShopConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class DiamondTabCompleter implements TabCompleter {

    private final ShopConfig shopConfig;

    public DiamondTabCompleter(ShopConfig shopConfig) {
        this.shopConfig = shopConfig;
    }

    @Override
    public List<String> onTabComplete(
        CommandSender sender,
        Command command,
        String alias,
        String[] args
    ) {
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
            List<String> availableCommands = sender.isOp()
                ? List.of("shop", "convert", "item", "reload", "balance")
                : List.of("shop", "convert");

            List<String> suggestions = new ArrayList<>();

            for (String suggestion : availableCommands) {
                if (suggestion.startsWith(input)) {
                    suggestions.add(suggestion);
                }
            }

            return suggestions;
        }

        if (!sender.isOp()) {
            return List.of();
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("balance")) {
            List<String> suggestions = new ArrayList<>();
            String input = args[1].toLowerCase(Locale.ROOT);

            for (String suggestion : List.of("add", "remove")) {
                if (suggestion.startsWith(input)) {
                    suggestions.add(suggestion);
                }
            }

            return suggestions;
        }

        if (args.length == 3
            && args[0].equalsIgnoreCase("balance")
            && (args[1].equalsIgnoreCase("add")
            || args[1].equalsIgnoreCase("remove"))) {
            List<String> suggestions = new ArrayList<>();
            String input = args[2].toLowerCase(Locale.ROOT);

            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                String name = onlinePlayer.getName();

                if (name.toLowerCase(Locale.ROOT).startsWith(input)) {
                    suggestions.add(name);
                }
            }

            return suggestions;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("convert")) {
            String input = args[1].toLowerCase(Locale.ROOT);
            List<String> suggestions = new ArrayList<>();

            for (String suggestion : List.of("30m", "1h")) {
                if (suggestion.startsWith(input)) {
                    suggestions.add(suggestion);
                }
            }

            return suggestions;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("item")) {
            if ("add".startsWith(args[1].toLowerCase(Locale.ROOT))) {
                return List.of("add");
            }
        }

        if (args.length == 3
            && args[0].equalsIgnoreCase("item")
            && args[1].equalsIgnoreCase("add")) {
            List<String> suggestions = new ArrayList<>();

            ConfigurationSection pages = shopConfig.getShop()
                .getConfigurationSection("pages");

            if (pages != null && !pages.getKeys(false).isEmpty()) {
                suggestions.addAll(pages.getKeys(false));
            } else {
                suggestions.add("page1");
            }

            String input = args[2].toLowerCase(Locale.ROOT);
            suggestions.removeIf(page -> !page.toLowerCase(Locale.ROOT).startsWith(input));

            return suggestions;
        }

        return List.of();
    }
}
