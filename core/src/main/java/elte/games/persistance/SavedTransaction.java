package elte.games.persistance;

import elte.games.enums.TransactionType;

public class SavedTransaction {
    public long timestamp;
    public long amount;
    public TransactionType type;
    public String description;
}
