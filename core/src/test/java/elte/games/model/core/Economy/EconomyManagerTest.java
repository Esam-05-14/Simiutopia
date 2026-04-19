package elte.games.model.core.Economy;

import elte.games.model.core.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EconomyManagerTest {

    private EconomyManager economy;
    private final long STARTING_BALANCE = 1000L;
    private final long BANKRUPTCY_THRESHOLD = -500L;

    // This runs before EVERY test to give us a fresh, clean bank account
    @BeforeEach
    void setUp() {
        economy = new EconomyManager(STARTING_BALANCE, BANKRUPTCY_THRESHOLD);
    }

    @Test
    void testInitialState() {
        assertEquals(STARTING_BALANCE, economy.getBalance(), "Starting balance should match constructor input.");
        assertEquals(0.15f, economy.getTaxRate(), "Default tax rate should be 15%.");
        assertFalse(economy.checkBankruptcy(), "Should not be bankrupt on start.");
        assertTrue(economy.getTxHistory().isEmpty(), "Transaction history should be empty on start.");
    }

    @Test
    void testAddIncomeAppliesTaxCorrectly() {
        // Arrange
        long grossIncome = 1000L;
        // Default tax is 15%, so tax = 150, net = 850

        // Act
        economy.addIncome(grossIncome, TransactionType.CARGO_DELIVERY);

        // Assert
        assertEquals(1850L, economy.getBalance(), "Balance should only increase by the NET income (850).");

        List<Transaction> history = economy.getTxHistory();
        assertEquals(1, history.size(), "Should log exactly one transaction.");

        Transaction latestTx = history.get(0);
        assertEquals(850L, latestTx.getAmount(), "Transaction ledger should record the NET income.");
        assertTrue(latestTx.getDescription().contains("Taxed 15.0%"), "Ledger should mention the tax rate.");
    }

    @Test
    void testNegativeIncomeIsIgnored() {
        economy.addIncome(-500L, TransactionType.CARGO_DELIVERY);
        assertEquals(STARTING_BALANCE, economy.getBalance(), "Negative income should be ignored.");
        assertTrue(economy.getTxHistory().isEmpty(), "Ignored income should not be logged.");
    }

    @Test
    void testDeductExpense() {
        // Act
        boolean isSolvent = economy.deductExpense(200L, TransactionType.MAINTENANCE);

        // Assert
        assertTrue(isSolvent, "Should return true because we are not bankrupt yet.");
        assertEquals(800L, economy.getBalance(), "Balance should decrease by 200.");

        List<Transaction> history = economy.getTxHistory();
        assertEquals(-200L, history.get(0).getAmount(), "Expense should be recorded as a negative number in the ledger.");
    }

    @Test
    void testBankruptcyTrigger() {
        // We start with 1000, threshold is -500.
        // Dropping the balance to -499 is safe. Dropping to -501 is bankruptcy.

        boolean solvent1 = economy.deductExpense(1499L, TransactionType.BUILD_COST);
        assertTrue(solvent1, "Balance is -499, should still be solvent.");
        assertFalse(economy.checkBankruptcy());

        boolean solvent2 = economy.deductExpense(2L, TransactionType.BUILD_COST);
        assertFalse(solvent2, "Balance is -501, should trigger bankruptcy.");
        assertTrue(economy.checkBankruptcy());
    }

    @Test
    void testTaxRateClamping() {
        // Test clamping above max
        economy.setTaxRate(0.80f);
        assertEquals(0.50f, economy.getTaxRate(), "Tax rate should clamp to a maximum of 50%.");

        // Test clamping below min
        economy.setTaxRate(-0.20f);
        assertEquals(0.0f, economy.getTaxRate(), "Tax rate should clamp to a minimum of 0%.");

        // Test valid rate
        economy.setTaxRate(0.25f);
        assertEquals(0.25f, economy.getTaxRate(), "Valid tax rates should be applied exactly.");
    }
}
