package functions.command;
import functions.diamond.DiamondConverter;
import functions.diamond.DiamondConverter.ConversionResult;
import functions.diamond.DiamondConverter.Status;
import java.util.Locale;
import java.util.Map;
import org.bukkit.entity.Player;
import utils.Language;

public class ConvertCommand {

    private final DiamondConverter converter;
    private final Language language;

    public ConvertCommand(DiamondConverter converter, Language language) {
        this.converter = converter;
        this.language = language;
    }

    public void execute(Player player, String[] args) {
        if (args.length != 2) {
            sendUsage(player);
            return;
        }

        String input = args[1].toLowerCase(Locale.ROOT);

        if (input.matches("-[0-9]+[mh]")) {
            language.send(player, "commands.diamond.convert.invalid-number", Map.of());
            return;
        }

        if (input.matches("[0-9]+[a-z]+") && !input.endsWith("m") && !input.endsWith("h")) {
            language.send(player, "commands.diamond.convert.invalid-unit", Map.of());
            return;
        }

        if (!input.matches("[0-9]+[mh]")) {
            language.send(player, "commands.diamond.convert.invalid-format", Map.of());
            return;
        }

        long amount;

        try {
            amount = Long.parseLong(input.substring(0, input.length() - 1));
        } catch (NumberFormatException exception) {
            language.send(player, "commands.diamond.convert.invalid-number", Map.of());
            return;
        }

        if (amount <= 0) {
            language.send(player, "commands.diamond.convert.invalid-number", Map.of());
            return;
        }

        long requestedSeconds;

        try {
            requestedSeconds = Math.multiplyExact(
                amount,
                input.endsWith("h") ? 3600L : 60L
            );
        } catch (ArithmeticException exception) {
            language.send(player, "commands.diamond.convert.invalid-number", Map.of());
            return;
        }

        ConversionResult result = converter.convert(
            player.getUniqueId(),
            requestedSeconds
        );

        if (result.status() == Status.BELOW_MINIMUM) {
            language.send(player, "commands.diamond.convert.minimum", Map.of());
            return;
        }

        if (result.status() == Status.INVALID_DURATION) {
            language.send(player, "commands.diamond.convert.invalid-duration", Map.of());
            return;
        }

        if (result.status() == Status.INSUFFICIENT_TIME) {
            language.send(player, "commands.diamond.convert.insufficient", Map.of(
                "available", formatTime(result.availableSeconds()),
                "required", formatTime(result.requestedSeconds())
            ));
            return;
        }

        if (result.status() == Status.BALANCE_LIMIT) {
            language.send(player, "commands.diamond.convert.balance-limit", Map.of());
            return;
        }

        if (result.status() == Status.SAVE_FAILED) {
            language.send(player, "commands.diamond.convert.save-failed", Map.of());
            return;
        }

        language.send(player, "commands.diamond.convert.success", Map.of(
            "converted", formatTime(result.requestedSeconds()),
            "diamonds", String.valueOf(result.diamonds())
        ));
    }

    private void sendUsage(Player player) {
        language.send(player, "commands.diamond.convert.usage", Map.of());
    }

    private String formatTime(long seconds) {
        if (seconds % 3600 == 0) {
            return (seconds / 3600) + "h";
        }

        return (seconds / 60) + "m";
    }
}
