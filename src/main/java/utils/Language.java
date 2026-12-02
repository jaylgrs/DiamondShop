package utils;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class Language {

    private final JavaPlugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private File langFile;
    private YamlConfiguration lang;

    public Language(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        File langFolder = new File(plugin.getDataFolder(), "lang");

        if (!langFolder.exists() && !langFolder.mkdirs()) {
            throw new IllegalStateException("Failed to create language folder.");
        }

        if (!langFolder.isDirectory()) {
            throw new IllegalStateException("Language path is not a directory.");
        }

        File newLangFile = new File(langFolder, "lang.yml");

        if (!newLangFile.exists()) {
            plugin.saveResource("lang/lang.yml", false);
        }

        if (!newLangFile.isFile()) {
            throw new IllegalStateException("lang.yml is not a regular file.");
        }

        YamlConfiguration configuration = new YamlConfiguration();

        try {
            configuration.load(newLangFile);
        } catch (IOException | InvalidConfigurationException exception) {
            throw new IllegalStateException(
                "Failed to load lang.yml: " + exception.getMessage(),
                exception
            );
        }

        langFile = newLangFile;
        lang = configuration;

        plugin.getLogger().info("Language file loaded successfully!");
    }

    public Component get(String path, Map<String, String> placeholders) {
        String message = lang.getString(path);

        if (message == null) {
            plugin.getLogger().warning(
                "Missing language message: " + path
            );

            message = "<red>Missing language message: " + path + "</red>";
        }

        return deserialize(path, message, placeholders);
    }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        if (lang.isList(path)) {
            List<String> messages = lang.getStringList(path);

            for (String message : messages) {
                sender.sendMessage(
                    deserialize(path, message, placeholders)
                );
            }

            return;
        }

        sender.sendMessage(get(path, placeholders));
    }

    private Component deserialize(
        String path,
        String message,
        Map<String, String> placeholders
    ) {
        String prefix = lang.getString("prefix", "");

        message = message.replace("%prefix%", prefix);

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }

            message = message.replace(
                "%" + entry.getKey() + "%",
                entry.getValue()
            );
        }

        try {
            return miniMessage.deserialize(message);
        } catch (Exception exception) {
            plugin.getLogger().warning(
                "Invalid MiniMessage formatting in language key: " + path
            );

            return Component.text("Invalid language message: " + path);
        }
    }
}
