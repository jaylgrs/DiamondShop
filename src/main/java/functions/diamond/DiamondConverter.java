package functions.diamond;
import data.player.Data;
import functions.player.PlaytimeTracker;
import java.util.UUID;

public class DiamondConverter {

    private static final long CONVERSION_TIME = 1800L;

    private final Data data;
    private final PlaytimeTracker playtimeTracker;

    public DiamondConverter(Data data, PlaytimeTracker playtimeTracker) {
        this.data = data;
        this.playtimeTracker = playtimeTracker;
    }

    public ConversionResult convert(UUID uuid, long requestedSeconds) {
        playtimeTracker.updateSession(uuid);

        long availableSeconds = data.getPlaytimeSeconds(uuid);

        if (requestedSeconds < CONVERSION_TIME) {
            return new ConversionResult(
                Status.BELOW_MINIMUM,
                requestedSeconds,
                availableSeconds,
                0
            );
        }

        if (requestedSeconds != CONVERSION_TIME && requestedSeconds % 3600L != 0) {
            return new ConversionResult(
                Status.INVALID_DURATION,
                requestedSeconds,
                availableSeconds,
                0
            );
        }

        if (availableSeconds < requestedSeconds) {
            return new ConversionResult(
                Status.INSUFFICIENT_TIME,
                requestedSeconds,
                availableSeconds,
                0
            );
        }

        long diamondAmount = requestedSeconds / CONVERSION_TIME;

        if (diamondAmount > Integer.MAX_VALUE) {
            return new ConversionResult(
                Status.BALANCE_LIMIT,
                requestedSeconds,
                availableSeconds,
                0
            );
        }

        int diamonds = (int) diamondAmount;
        long consumedSeconds = diamondAmount * CONVERSION_TIME;
        long remainingSeconds = availableSeconds - consumedSeconds;

        if (!data.convertPlaytimeAndSave(uuid, consumedSeconds, diamonds)) {
            int currentBalance = data.getDiamonds(uuid);

            if (currentBalance > Integer.MAX_VALUE - diamonds) {
                return new ConversionResult(
                    Status.BALANCE_LIMIT,
                    requestedSeconds,
                    availableSeconds,
                    0
                );
            }

            if (data.getPlaytimeSeconds(uuid) < consumedSeconds) {
                return new ConversionResult(
                    Status.INSUFFICIENT_TIME,
                    requestedSeconds,
                    data.getPlaytimeSeconds(uuid),
                    0
                );
            }

            return new ConversionResult(
                Status.SAVE_FAILED,
                requestedSeconds,
                availableSeconds,
                0
            );
        }

        return new ConversionResult(
            Status.SUCCESS,
            requestedSeconds,
            remainingSeconds,
            diamonds
        );
    }

    public enum Status {
        SUCCESS,
        BELOW_MINIMUM,
        INVALID_DURATION,
        INSUFFICIENT_TIME,
        BALANCE_LIMIT,
        SAVE_FAILED
    }

    public record ConversionResult(
        Status status,
        long requestedSeconds,
        long availableSeconds,
        int diamonds
    ) {
    }
}
