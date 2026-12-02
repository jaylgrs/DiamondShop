package functions.command;
import data.player.Data;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import utils.Language;

public class BalanceCommand {

    private final Data data;
    private final Language language;

    public BalanceCommand(Data data, Language language) {
        this.data = data;
        this.language = language;
    }

    public void execute(CommandSender sender, String[] args) {
        String basePath = "commands.diamond.admin.balance";

        if (args.length != 4
            || (!args[1].equalsIgnoreCase("add")
            && !args[1].equalsIgnoreCase("remove"))) {
            language.send(sender, basePath + ".usage", Map.of());
            return;
        }

        if (sender instanceof Player player && !player.isOp()) {
            language.send(sender, basePath + ".permission", Map.of());
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayerIfCached(args[2]);

        if (target == null) {
            language.send(sender, basePath + ".player-not-found", Map.of());
            return;
        }

        int amount;

        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException exception) {
            language.send(sender, basePath + ".invalid-amount", Map.of());
            return;
        }

        if (amount <= 0) {
            language.send(sender, basePath + ".positive-amount", Map.of());
            return;
        }

        UUID uuid = target.getUniqueId();
        int currentBalance = data.getDiamonds(uuid);
        boolean adding = args[1].equalsIgnoreCase("add");

        String targetName = target.getName() != null
            ? target.getName()
            : args[2];

        if (adding) {
            if (amount > Integer.MAX_VALUE - currentBalance) {
                language.send(sender, basePath + ".balance-limit", Map.of());
                return;
            }

            if (!data.addDiamondsAndSave(uuid, amount)) {
                language.send(sender, basePath + ".save-failed", Map.of());
                return;
            }
        } else {
            if (currentBalance < amount) {
                language.send(sender, basePath + ".insufficient", Map.of(
                    "balance", String.valueOf(currentBalance),
                    "amount", String.valueOf(amount)
                ));
                return;
            }

            if (!data.removeDiamondsAndSave(uuid, amount)) {
                language.send(sender, basePath + ".save-failed", Map.of());
                return;
            }
        }

        int newBalance = data.getDiamonds(uuid);

        language.send(sender, basePath + (adding ? ".add-success" : ".remove-success"), Map.of(
            "amount", String.valueOf(amount),
            "player", targetName
        ));

        language.send(sender, basePath + ".new-balance", Map.of(
            "player", targetName,
            "balance", String.valueOf(newBalance)
        ));

        Player onlineTarget = target.getPlayer();

        if (onlineTarget != null) {
            language.send(
                onlineTarget,
                basePath + (adding ? ".add-notification" : ".remove-notification"),
                Map.of("amount", String.valueOf(amount))
            );

            language.send(onlineTarget, basePath + ".recipient-balance", Map.of(
                "balance", String.valueOf(newBalance)
            ));
        }
    }
}
