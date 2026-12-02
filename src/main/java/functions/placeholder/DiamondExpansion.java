package functions.placeholder;
import data.player.Data;
import functions.player.PlaytimeTracker;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public class DiamondExpansion extends PlaceholderExpansion {

    private final Data data;
    private final PlaytimeTracker playtimeTracker;

    public DiamondExpansion(Data data, PlaytimeTracker playtimeTracker) {
        this.data = data;
        this.playtimeTracker = playtimeTracker;
    }

    @Override
    public String getIdentifier() {
        return "diamondshop";
    }

    @Override
    public String getAuthor() {
        return "Jay";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return "0";
        }

        if (params.equalsIgnoreCase("balance")) {
            return String.valueOf(data.getDiamonds(player.getUniqueId()));
        }

        if (params.equalsIgnoreCase("playtime")) {
            long seconds = playtimeTracker.getPlaytimeSeconds(player.getUniqueId());
            long hours = seconds / 3600;
            long minutes = (seconds % 3600) / 60;

            if (hours > 0) {
                return hours + "h " + minutes + "m";
            }

            return minutes + "m";
        }

        return null;
    }
}
