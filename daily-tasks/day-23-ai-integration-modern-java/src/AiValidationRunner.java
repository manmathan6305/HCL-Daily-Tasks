import model.BankAccount;
import model.BankTransaction;
import model.OrderRecord;
import model.OrderStatus;
import service.BankingStreamAuditService;
import service.OrderStreamValidationService;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Day 23 Master Verification Runner: AI Integration (Modern Java + SQL)
 *
 * Verifies:
 *   1. All 3 Hands-On Drill Stream Pipelines (buggy AI behavior vs corrected verified output)
 *   2. All 3 Smart Banking Project Stream Pipelines (buggy AI behavior vs corrected verified output)
 *   3. Immutability & Sequential/Parallel Equivalence
 *   4. Automated SQL Verification Suite via test_runner.py (if invoked from day-23 folder)
 */
public class AiValidationRunner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("  HCL Day 23: AI Integration (Modern Java + SQL) - Validation Engine      ");
        System.out.println("==========================================================================\n");

        verifyHandsOnOrderStreams();
        verifyProjectBankingStreams();
        runPythonSqlValidatorIfPresent();

        System.out.println("\n==========================================================================");
        System.out.println("  Done When Validation: Every AI output verified against known results: PASS!");
        System.out.println("==========================================================================");
    }

    private static void verifyHandsOnOrderStreams() {
        System.out.println("--- PART 1: HANDS-ON DRILL (3 E-COMMERCE STREAM PIPELINES) ---");
        OrderStreamValidationService service = new OrderStreamValidationService();
        List<OrderRecord> dataset = buildDeterministicOrderDataset();

        // Pipeline 1: Delivered Revenue by Category
        Map<String, Double> expectedCat = Map.of(
                "Electronics", 950.0,
                "Office", 600.0,
                "Audio", 250.0,
                "Books", 45.0
        );
        String buggyStatus;
        try {
            Map<String, Double> buggyCat = service.buggyAiDeliveredRevenueByCategory(dataset);
            assertTrue(!buggyCat.equals(expectedCat),
                    "Buggy AI Pipeline 1 unexpectedly matched expected (should have leaked PENDING order or lost updates!)");
            buggyStatus = "Electronics=$%.2f (leaked PENDING/race)".formatted(buggyCat.getOrDefault("Electronics", -1.0));
        } catch (java.util.ConcurrentModificationException | NullPointerException raceEx) {
            buggyStatus = "crashed with " + raceEx.getClass().getSimpleName() + " (parallel HashMap race)";
        }

        Map<String, Double> fixedCatSeq = service.fixedDeliveredRevenueByCategory(dataset, false);
        Map<String, Double> fixedCatPar = service.fixedDeliveredRevenueByCategory(dataset, true);

        assertEquals(expectedCat, fixedCatSeq, "Pipeline 1 (Sequential) exact category totals");
        assertEquals(expectedCat, fixedCatPar, "Pipeline 1 (Parallel) exact category totals");
        assertUnmodifiable(() -> fixedCatSeq.put("Hack", 1.0), "Pipeline 1 Map immutability");
        System.out.printf("  [STREAM 1 PASS] Buggy %s -> Fixed Electronics=$%.2f | Categories=%d%n",
                buggyStatus, fixedCatSeq.get("Electronics"), fixedCatSeq.size());

        // Pipeline 2: Customer Spend Map (Collectors.toMap Duplicate Key Fix)
        boolean threwDuplicateKey = false;
        try {
            service.buggyAiSpendByCustomer(dataset);
        } catch (IllegalStateException ex) {
            threwDuplicateKey = true;
            System.out.println("  [STREAM 2 BUG REPRODUCED] Buggy AI crashed as expected: " + ex.getMessage());
        }
        assertTrue(threwDuplicateKey, "Buggy AI Pipeline 2 should throw IllegalStateException on duplicate customerId");

        Map<String, Double> expectedCustSpend = Map.of(
                "C-01", 550.0,
                "C-02", 250.0,
                "C-03", 1045.0
        );
        Map<String, Double> fixedCustSpend = service.fixedSpendByCustomer(dataset);
        assertEquals(expectedCustSpend, fixedCustSpend, "Pipeline 2 customer spend totals");
        assertUnmodifiable(() -> fixedCustSpend.put("C-99", 99.0), "Pipeline 2 Map immutability");
        System.out.printf("  [STREAM 2 PASS] Fixed customer spend: %s%n", fixedCustSpend);

        // Pipeline 3: High-Value Distinct Delivered Product List (>= $100.00)
        String buggyProducts = service.buggyAiHighValueProductList(dataset, 100.0);
        String expectedProducts = "4K Monitor, Ergonomic Chair, Studio Headphones, USB-C Dock";
        String fixedProducts = service.fixedHighValueProductList(dataset, 100.0);

        assertTrue(!buggyProducts.equals(expectedProducts),
                "Buggy AI Pipeline 3 unexpectedly matched clean output");
        assertEquals(expectedProducts, fixedProducts, "Pipeline 3 distinct sorted product list");
        System.out.printf("  [STREAM 3 BUG REPRODUCED] Buggy: \"%s\"%n", buggyProducts);
        System.out.printf("  [STREAM 3 PASS]           Fixed: \"%s\"%n", fixedProducts);
    }

    private static void verifyProjectBankingStreams() {
        System.out.println("\n--- PART 2: SMART BANKING PROJECT (3 AI STREAM CORRECTIONS) ---");
        BankingStreamAuditService service = new BankingStreamAuditService();
        List<BankAccount> accounts = buildDeterministicBankAccounts();
        List<BankTransaction> transactions = buildDeterministicBankTransactions();

        // Project Stream 1: Active Portfolio by Account Type
        Map<BankAccount.Type, Double> buggyPortfolio = service.buggyAiPortfolioByType(accounts);
        Map<BankAccount.Type, BigDecimal> expectedPortfolio = Map.of(
                BankAccount.Type.SAVINGS, new BigDecimal("70000.00"),
                BankAccount.Type.CURRENT, new BigDecimal("60000.00"),
                BankAccount.Type.SALARY, new BigDecimal("55000.00")
        );
        Map<BankAccount.Type, BigDecimal> fixedPortfolio = service.fixedActivePortfolioByType(accounts);
        assertTrue(buggyPortfolio.get(BankAccount.Type.SAVINGS) > 70000.00,
                "Buggy Project Stream 1 should inflate SAVINGS with FROZEN balance");
        assertEquals(expectedPortfolio, fixedPortfolio, "Project Stream 1 active portfolio by type");
        assertUnmodifiable(() -> fixedPortfolio.put(BankAccount.Type.SAVINGS, BigDecimal.ZERO),
                "Project Stream 1 Map immutability");
        System.out.printf("  [PROJECT STREAM 1 PASS] Buggy SAVINGS=%.2f (included FROZEN) -> Fixed SAVINGS=%s%n",
                buggyPortfolio.get(BankAccount.Type.SAVINGS), fixedPortfolio.get(BankAccount.Type.SAVINGS));

        // Project Stream 2: Active Account Numbers Grouped by Customer
        boolean threwCustCrash = false;
        try {
            service.buggyAiCustomerAccountLookup(accounts);
        } catch (IllegalStateException ex) {
            threwCustCrash = true;
            System.out.println("  [PROJECT STREAM 2 BUG REPRODUCED] Buggy AI crashed as expected: " + ex.getMessage());
        }
        assertTrue(threwCustCrash, "Buggy Project Stream 2 should crash on multi-account customer CUST-B01");

        Map<String, List<String>> expectedCustomerAccounts = Map.of(
                "CUST-B01", List.of("ACC-B101", "ACC-B102"),
                "CUST-B02", List.of("ACC-B201"),
                "CUST-B04", List.of("ACC-B401")
        );
        Map<String, List<String>> fixedCustomerAccounts = service.fixedCustomerActiveAccounts(accounts);
        assertEquals(expectedCustomerAccounts, fixedCustomerAccounts, "Project Stream 2 customer active accounts");
        assertUnmodifiable(() -> fixedCustomerAccounts.get("CUST-B01").add("HACK"),
                "Project Stream 2 inner list immutability");
        System.out.printf("  [PROJECT STREAM 2 PASS] Fixed customer active accounts: %s%n", fixedCustomerAccounts);

        // Project Stream 3: High-Value Debit Compliance Alerts (>= 15,000.00)
        BigDecimal threshold = new BigDecimal("15000.00");
        List<String> buggyAlerts = service.buggyAiComplianceAlerts(transactions, threshold);
        List<String> expectedAlerts = List.of(
                "TXN-B07 | ACC-B401 | DEBIT $35000.00 (Laptop EMI payoff)",
                "TXN-B03 | ACC-B102 | DEBIT $22000.00 (Vendor settlement)",
                "TXN-B02 | ACC-B101 | DEBIT $15000.00 (Rent NEFT)"
        );
        List<String> fixedAlerts = service.fixedComplianceAlerts(transactions, threshold);
        assertTrue(buggyAlerts.size() == 7 && buggyAlerts.contains(null),
                "Buggy Project Stream 3 should contain null gaps from block lambda");
        assertEquals(expectedAlerts, fixedAlerts, "Project Stream 3 compliance alerts");
        assertUnmodifiable(() -> fixedAlerts.add("FAKE"), "Project Stream 3 List immutability");
        System.out.printf("  [PROJECT STREAM 3 PASS] Buggy had %d rows (with nulls) -> Fixed %d clean sorted alerts%n",
                buggyAlerts.size(), fixedAlerts.size());
    }

    private static void runPythonSqlValidatorIfPresent() {
        File runner = List.of(
                new File("test_runner.py"),
                new File("../test_runner.py"),
                new File("daily-tasks/day-23-ai-integration-modern-java/test_runner.py")
        ).stream().filter(File::exists).findFirst().orElse(null);

        if (runner == null) {
            System.out.println("\n[INFO] test_runner.py not found in working directory; skipping nested Python invocation.");
            return;
        }
        System.out.println("\n--- PART 3: RUNNING PYTHON SQL VERIFICATION SUITE ---");
        try {
            ProcessBuilder pb = new ProcessBuilder("python", runner.getPath());
            pb.redirectErrorStream(true);
            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  " + line);
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new AssertionError("Python SQL test_runner.py exited with non-zero code: " + exitCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed running Python SQL validator", e);
        }
    }

    private static List<OrderRecord> buildDeterministicOrderDataset() {
        return List.of(
                new OrderRecord("ORD-1", "C-01", "Electronics", "4K Monitor", 1, 400.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-2", "C-01", "Electronics", "USB-C Dock", 1, 150.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-3", "C-01", "Electronics", "Mechanical Keyboard", 1, 100.0, OrderStatus.PENDING),
                new OrderRecord("ORD-4", "C-02", "Audio", "Studio Headphones", 1, 250.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-5", "C-03", "Office", "Ergonomic Chair", 2, 300.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-6", "C-03", "Electronics", "4K Monitor", 1, 400.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-7", "C-03", "Books", "Clean Code Book", 1, 45.0, OrderStatus.DELIVERED),
                new OrderRecord("ORD-8", "C-04", "Electronics", "Webcam HD", 1, 120.0, OrderStatus.CANCELLED)
        );
    }

    private static List<BankAccount> buildDeterministicBankAccounts() {
        return List.of(
                new BankAccount("ACC-B101", "CUST-B01", BankAccount.Type.SAVINGS, new BigDecimal("40000.00"), BankAccount.Status.ACTIVE),
                new BankAccount("ACC-B102", "CUST-B01", BankAccount.Type.CURRENT, new BigDecimal("60000.00"), BankAccount.Status.ACTIVE),
                new BankAccount("ACC-B201", "CUST-B02", BankAccount.Type.SAVINGS, new BigDecimal("30000.00"), BankAccount.Status.ACTIVE),
                new BankAccount("ACC-B202", "CUST-B02", BankAccount.Type.CURRENT, new BigDecimal("20000.00"), BankAccount.Status.DORMANT),
                new BankAccount("ACC-B401", "CUST-B04", BankAccount.Type.SALARY, new BigDecimal("55000.00"), BankAccount.Status.ACTIVE),
                new BankAccount("ACC-B501", "CUST-B05", BankAccount.Type.SAVINGS, new BigDecimal("15000.00"), BankAccount.Status.FROZEN)
        );
    }

    private static List<BankTransaction> buildDeterministicBankTransactions() {
        return List.of(
                new BankTransaction("TXN-B01", "ACC-B101", BankTransaction.TxnType.CREDIT, new BigDecimal("10000.00"), "Salary credit"),
                new BankTransaction("TXN-B02", "ACC-B101", BankTransaction.TxnType.DEBIT, new BigDecimal("15000.00"), "Rent NEFT"),
                new BankTransaction("TXN-B03", "ACC-B102", BankTransaction.TxnType.DEBIT, new BigDecimal("22000.00"), "Vendor settlement"),
                new BankTransaction("TXN-B04", "ACC-B201", BankTransaction.TxnType.CREDIT, new BigDecimal("40000.00"), "Bonus deposit"),
                new BankTransaction("TXN-B05", "ACC-B201", BankTransaction.TxnType.DEBIT, new BigDecimal("12000.00"), "Utility bill"),
                new BankTransaction("TXN-B06", "ACC-B401", BankTransaction.TxnType.CREDIT, new BigDecimal("55000.00"), "Payroll credit"),
                new BankTransaction("TXN-B07", "ACC-B401", BankTransaction.TxnType.DEBIT, new BigDecimal("35000.00"), "Laptop EMI payoff")
        );
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("ASSERTION FAILED: " + message);
        }
    }

    private static <T> void assertEquals(T expected, T actual, String label) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + " mismatch! Expected=" + expected + ", Actual=" + actual);
        }
    }

    private static void assertUnmodifiable(Runnable mutationAttempt, String label) {
        try {
            mutationAttempt.run();
            throw new AssertionError(label + " failed: collection allowed external mutation!");
        } catch (UnsupportedOperationException expected) {
            // Expected defensive immutability behavior
        }
    }
}
