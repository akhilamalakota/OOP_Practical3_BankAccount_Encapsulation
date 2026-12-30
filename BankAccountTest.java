/*
 * Practical session 3 - AM25417406 Object-Oriented Programming with Java
 * BankAccount with private fields and accessors/mutators that keep balance
 * non-negative. Test cases show the invariant cannot be broken from outside.
 */

class BankAccount {
    // Private fields: cannot be accessed directly from outside the class
    private final String accountNumber;
    private String holderName;
    private double balance;

    public BankAccount(String accountNumber, String holderName, double openingBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty");
        }
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Holder name cannot be empty");
        }
        if (openingBalance < 0) {
            throw new IllegalArgumentException(
                    "Opening balance cannot be negative: " + openingBalance);
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = openingBalance;
    }

    // Accessors (getters)
    public String getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    // Mutator with validation
    public void setHolderName(String holderName) {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Holder name cannot be empty");
        }
        this.holderName = holderName;
    }

    // Controlled operations: the only ways to change balance
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive: " + amount);
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive: " + amount);
        }
        if (amount > balance) {
            throw new IllegalArgumentException(
                    "Insufficient funds: cannot withdraw " + amount + " from balance " + balance);
        }
        balance -= amount;
    }

    @Override
    public String toString() {
        return "BankAccount{accountNumber='" + accountNumber + "', holderName='" +
                holderName + "', balance=" + String.format("%.2f", balance) + "}";
    }
}

public class BankAccountTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== BankAccount Encapsulation Test Cases ===\n");

        // Test 1: valid construction
        BankAccount acc = new BankAccount("ACC1001", "Akhil Amalakota", 1000.0);
        expect("Test 1  - valid construction",
                acc.getBalance() == 1000.0 && acc.getAccountNumber().equals("ACC1001"));

        // Test 2: valid deposit
        acc.deposit(500.0);
        expect("Test 2  - deposit 500", acc.getBalance() == 1500.0);

        // Test 3: valid withdrawal
        acc.withdraw(300.0);
        expect("Test 3  - withdraw 300", acc.getBalance() == 1200.0);

        // Test 4: reject negative deposit
        expectThrows("Test 4  - reject negative deposit", IllegalArgumentException.class,
                () -> acc.deposit(-100.0));
        expect("         balance unchanged after failed deposit", acc.getBalance() == 1200.0);

        // Test 5: reject zero deposit
        expectThrows("Test 5  - reject zero deposit", IllegalArgumentException.class,
                () -> acc.deposit(0.0));

        // Test 6: reject withdrawal larger than balance
        expectThrows("Test 6  - reject overdraft withdrawal", IllegalArgumentException.class,
                () -> acc.withdraw(5000.0));
        expect("         balance unchanged after overdraft", acc.getBalance() == 1200.0);

        // Test 7: reject negative withdrawal
        expectThrows("Test 7  - reject negative withdrawal", IllegalArgumentException.class,
                () -> acc.withdraw(-50.0));

        // Test 8: reject negative opening balance
        expectThrows("Test 8  - reject negative opening balance", IllegalArgumentException.class,
                () -> new BankAccount("ACC2000", "Bad", -1.0));

        // Test 9: reject empty holder name mutation
        expectThrows("Test 9  - reject empty holder name", IllegalArgumentException.class,
                () -> acc.setHolderName(""));

        // Test 10: valid name change
        acc.setHolderName("Akhil A.");
        expect("Test 10 - valid name change", acc.getHolderName().equals("Akhil A."));

        // Test 11: withdraw exact balance to zero (boundary, still non-negative)
        acc.withdraw(1200.0);
        expect("Test 11 - withdraw exact balance to zero", acc.getBalance() == 0.0);

        // Test 12: cannot withdraw from zero balance
        expectThrows("Test 12 - reject withdrawal from zero balance", IllegalArgumentException.class,
                () -> acc.withdraw(1.0));

        // Demonstrate that private access is impossible from outside
        System.out.println("\n=== Encapsulation proof ===");
        System.out.println("acc.balance  -> COMPILE ERROR if uncommented (balance has private access)");
        System.out.println("acc.accountNumber = \"X\" -> COMPILE ERROR (private and final)");
        System.out.println("Only public methods can change state, and they enforce the invariant.");
        System.out.println("Final account state: " + acc);

        System.out.println("\n=== Summary ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        if (failed == 0) {
            System.out.println("ALL TESTS PASSED - balance invariant cannot be broken from outside.");
        } else {
            System.out.println("SOME TESTS FAILED");
            System.exit(1);
        }
    }

    private static void expect(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    private static void expectThrows(String name, Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
            System.out.println("[FAIL] " + name + " (no exception thrown)");
            failed++;
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                System.out.println("[PASS] " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
                passed++;
            } else {
                System.out.println("[FAIL] " + name + " (wrong exception: " + t + ")");
                failed++;
            }
        }
    }
}
