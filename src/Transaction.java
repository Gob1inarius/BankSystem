import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Одна запись журнала транзакций.
 */
public class Transaction {

    public enum Type {
        CREATE, DEPOSIT, WITHDRAW, TRANSFER
    }

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final int number;
    private final Type type;
    private final int fromId;
    private final int toId;
    private final long amount;
    private final boolean success;
    private final String message;
    private final LocalDateTime time;
    private final String threadName;

    public Transaction(int number, Type type, int fromId, int toId,
            long amount, boolean success, String message) {
        this.number = number;
        this.type = type;
        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
        this.success = success;
        this.message = message;
        this.time = LocalDateTime.now();
        this.threadName = Thread.currentThread().getName();
    }

    public int getNumber() {
        return number;
    }

    public Type getType() {
        return type;
    }

    public boolean isSuccess() {
        return success;
    }

    @Override
    public String toString() {
        return "#" + number + " [" + time.format(FORMAT) + "] [" + threadName + "] "
                + type + " from=" + fromId + " to=" + toId + " amount=" + amount
                + " -> " + (success ? "OK" : "FAIL") + " (" + message + ")";
    }
}