package elte.games.model.core.Economy;
import elte.games.enums.TransactionType;

public class Transaction {
    private final long timestamp;
    private final long amount;
    private final TransactionType type;
    private final String description;

    public Transaction(long amount, TransactionType type, String description) {
        this.timestamp = System.currentTimeMillis();
        this.amount = amount;
        this.type = type;
        this.description = description;
    }
    public Transaction(long timestamp, long amount, TransactionType type, String description) {
        this.timestamp = timestamp;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }

    public long getAmount() {
        return amount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public TransactionType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}
