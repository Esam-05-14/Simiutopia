package elte.games.model.core.Economy;
import elte.games.enums.TransactionType;
import java.util.ArrayList;
import java.util.List;
public class EconomyManager {
    private long currentBalance;
    private final List<Transaction> txHistory;
    private final long bankruptcyThreshold;
    // --- NEW: Tax System Variables ---
    private float taxRate = 0.15f; // Default 15% tax
    private long totalTaxesPaid = 0L;

    public EconomyManager(long startingBalance, long threshold) {
        this.currentBalance = startingBalance;
        this.bankruptcyThreshold = threshold;
        this.txHistory = new ArrayList<>();
    }

    public void addIncome(long grossAmount, TransactionType type) {
        if (grossAmount < 0) return;

        // 1. Calculate the government's cut
        long taxDeduction = (long) (grossAmount * taxRate);

        // 2. Calculate what the player actually keeps
        long netIncome = grossAmount - taxDeduction;

        // 3. Update the bank accounts
        currentBalance += netIncome;
        totalTaxesPaid += taxDeduction;

        // 4. Log it in the ledger (showing the net income and acknowledging the tax)
        txHistory.add(new Transaction(netIncome, type, "Net Income: " + type.name() + " (Taxed " + Math.round((taxRate * 100) * 100.0) / 100.0 + "%)"));

        // Console output for debugging
        System.out.println("Gross: $" + grossAmount + " | Tax: -$" + taxDeduction + " | Net: $" + netIncome);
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

    // --- NEW: Methods for your future UI Slider ---
    public float getTaxRate() {
        return taxRate;
    }
    public void setTaxRate(float newRate) {
        // Safety check: Clamp the tax rate between 0% and 50%
        // This prevents the player from setting a negative tax (free money)
        // or a 100% tax (instant game over) via the UI slider.
        this.taxRate = Math.max(0.0f, Math.min(newRate, 0.50f));
        System.out.println("Tax rate adjusted to: " + (this.taxRate * 100) + "%");
    }

    public String getFinancialReport() {
        // Updated to include the total taxes paid!
        return String.format("Current Balance: %d | Total Transactions: %d | Total Taxes Paid: %d",
            currentBalance, txHistory.size(), totalTaxesPaid);
    }
    public List<Transaction> getTxHistory() {
        return new ArrayList<>(txHistory);
    }

    public void restoreTransactions(List<Transaction> transactions) {
        txHistory.clear();
        if (transactions != null) {
            txHistory.addAll(transactions);
        }
    }
}
