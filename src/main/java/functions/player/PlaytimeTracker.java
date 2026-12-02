package functions.player;
import data.player.Data;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlaytimeTracker implements Listener {

    private final Data data;
    private final Map<UUID, Long> sessionStart = new HashMap<>();

    public PlaytimeTracker(JavaPlugin plugin, Data data) {
        this.data = data;

        for (Player player : plugin.getServer().getOnlinePlayers()) {
            sessionStart.put(player.getUniqueId(), System.currentTimeMillis());
        }

        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        plugin.getServer().getScheduler().runTaskTimer(
            plugin,
            this::saveActiveSessions,
            1200L,
            1200L
        );
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        sessionStart.put(uuid, System.currentTimeMillis());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        saveSession(event.getPlayer().getUniqueId());
    }

    public long getPlaytimeSeconds(UUID uuid) {
        long totalSeconds = data.getPlaytimeSeconds(uuid);
        Long start = sessionStart.get(uuid);

        if (start != null) {
            long elapsedSeconds = (System.currentTimeMillis() - start) / 1000;

            if (elapsedSeconds > 0 && totalSeconds <= Long.MAX_VALUE - elapsedSeconds) {
                totalSeconds += elapsedSeconds;
            } else if (elapsedSeconds > 0) {
                return Long.MAX_VALUE;
            }
        }

        return totalSeconds;
    }

    public void updateSession(UUID uuid) {
        Long start = sessionStart.get(uuid);

        if (start == null) {
            return;
        }

        long elapsedSeconds = (System.currentTimeMillis() - start) / 1000;

        if (elapsedSeconds <= 0) {
            return;
        }

        long currentPlaytime = data.getPlaytimeSeconds(uuid);

        if (currentPlaytime > Long.MAX_VALUE - elapsedSeconds) {
            return;
        }

        data.addPlaytimeSeconds(uuid, elapsedSeconds);
        sessionStart.put(uuid, start + (elapsedSeconds * 1000));
    }

    public void saveSession(UUID uuid) {
        if (!sessionStart.containsKey(uuid)) {
            return;
        }

        updateSession(uuid);
        sessionStart.remove(uuid);
        data.save();
    }

    public void saveActiveSessions() {
        for (UUID uuid : sessionStart.keySet().toArray(new UUID[0])) {
            updateSession(uuid);
        }

        data.save();
    }

    public void saveAllSessions() {
        for (UUID uuid : sessionStart.keySet().toArray(new UUID[0])) {
            updateSession(uuid);
        }

        if (data.save()) {
            sessionStart.clear();
        }
    }
}
