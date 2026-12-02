package data.player;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class Data {

    private final JavaPlugin plugin;
    private final File dataFile;
    private final YamlConfiguration data;

    public Data(JavaPlugin plugin) {
        this.plugin = plugin;

        File dataFolder = plugin.getDataFolder();

        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new IllegalStateException("Failed to create plugin data folder.");
        }

        if (!dataFolder.isDirectory()) {
            throw new IllegalStateException("Plugin data path is not a directory.");
        }

        this.dataFile = new File(dataFolder, "players.yml");
        this.data = new YamlConfiguration();

        if (dataFile.exists()) {
            try {
                data.load(dataFile);
            } catch (IOException | InvalidConfigurationException exception) {
                throw new IllegalStateException(
                    "Failed to load player data: " + exception.getMessage(),
                    exception
                );
            }
        }
    }

    public synchronized int getDiamonds(UUID uuid) {
        return data.getInt(uuid + ".diamonds", 0);
    }

    public synchronized void addDiamonds(UUID uuid, int amount) {
        if (amount <= 0) {
            return;
        }

        int current = getDiamonds(uuid);

        if (amount > Integer.MAX_VALUE - current) {
            return;
        }

        data.set(uuid + ".diamonds", current + amount);
    }

    public synchronized boolean removeDiamonds(UUID uuid, int amount) {
        if (amount <= 0) {
            return false;
        }

        int current = getDiamonds(uuid);

        if (current < amount) {
            return false;
        }

        data.set(uuid + ".diamonds", current - amount);
        return true;
    }

    public synchronized void setDiamonds(UUID uuid, int amount) {
        data.set(uuid + ".diamonds", Math.max(0, amount));
    }

    public synchronized long getPlaytimeSeconds(UUID uuid) {
        return data.getLong(uuid + ".playtime-seconds", 0L);
    }

    public synchronized void addPlaytimeSeconds(UUID uuid, long seconds) {
        if (seconds <= 0) {
            return;
        }

        long current = getPlaytimeSeconds(uuid);

        if (current > Long.MAX_VALUE - seconds) {
            return;
        }

        data.set(uuid + ".playtime-seconds", current + seconds);
    }

    public synchronized void setPlaytimeSeconds(UUID uuid, long seconds) {
        data.set(uuid + ".playtime-seconds", Math.max(0L, seconds));
    }

    public synchronized boolean addDiamondsAndSave(UUID uuid, int amount) {
        if (amount <= 0) {
            return false;
        }

        int current = getDiamonds(uuid);

        if (amount > Integer.MAX_VALUE - current) {
            return false;
        }

        data.set(uuid + ".diamonds", current + amount);

        if (save()) {
            return true;
        }

        data.set(uuid + ".diamonds", current);
        return false;
    }

    public synchronized boolean removeDiamondsAndSave(UUID uuid, int amount) {
        if (amount <= 0) {
            return false;
        }

        int current = getDiamonds(uuid);

        if (current < amount) {
            return false;
        }

        data.set(uuid + ".diamonds", current - amount);

        if (save()) {
            return true;
        }

        data.set(uuid + ".diamonds", current);
        return false;
    }

    public synchronized boolean convertPlaytimeAndSave(
        UUID uuid,
        long consumedSeconds,
        int diamonds
    ) {
        if (consumedSeconds <= 0 || diamonds <= 0) {
            return false;
        }

        long currentPlaytime = getPlaytimeSeconds(uuid);
        int currentDiamonds = getDiamonds(uuid);

        if (currentPlaytime < consumedSeconds
            || diamonds > Integer.MAX_VALUE - currentDiamonds) {
            return false;
        }

        data.set(uuid + ".playtime-seconds", currentPlaytime - consumedSeconds);
        data.set(uuid + ".diamonds", currentDiamonds + diamonds);

        if (save()) {
            return true;
        }

        data.set(uuid + ".playtime-seconds", currentPlaytime);
        data.set(uuid + ".diamonds", currentDiamonds);
        return false;
    }

    public synchronized boolean save() {
        File temporaryFile = new File(dataFile.getParentFile(), "players.yml.tmp");

        try {
            data.save(temporaryFile);

            try {
                Files.move(
                    temporaryFile.toPath(),
                    dataFile.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                    temporaryFile.toPath(),
                    dataFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            return true;
        } catch (IOException exception) {
            plugin.getLogger().log(
                Level.SEVERE,
                "Failed to save player data: " + exception.getMessage(),
                exception
            );

            return false;
        } finally {
            try {
                Files.deleteIfExists(temporaryFile.toPath());
            } catch (IOException exception) {
                plugin.getLogger().warning(
                    "Failed to delete temporary player data file: "
                    + exception.getMessage()
                );
            }
        }
    }
}
