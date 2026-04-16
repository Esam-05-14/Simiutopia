package elte.games.model.core.Economy;
import elte.games.enums.TransactionType;
import java.util.ArrayList;
import java.util.List;
public class EconomyManager {
    private long currentBalance;
    private final List<Transaction> txHistory;
    private final long bankruptcyThreshold;

    public EconomyManager(long startingBalance, long threshold) {
        this.currentBalance = startingBalance;
        this.bankruptcyThreshold = threshold;
        this.txHistory = new ArrayList<>();
    }

    public void addIncome(long amount, TransactionType type) {
        if (amount < 0) return;

        currentBalance += amount;
        txHistory.add(new Transaction(amount, type, "Income: " + type.name()));
    }

    public boolean deductExpense(long amount, TransactionType type) {
        if (amount < 0) return false;

        currentBalance -= amount;
        txHistory.add(new Transaction(-amount, type, "Expense: " + type.name()));

        return !checkBankruptcy();
    }

    public boolean checkBankruptcy() {
        return currentBalance < bankruptcyThreshold;
    }

    public long getBalance() {
        return currentBalance;
    }
    public void setBalance(long savedBalance) {
        this.currentBalance = savedBalance;
    }

    public String getFinancialReport() {
        return String.format("Current Balance: %d | Total Transactions: %d",
            currentBalance, txHistory.size());
    }

    public List<Transaction> getTxHistory() {
        return new ArrayList<>(txHistory);
    }
}
