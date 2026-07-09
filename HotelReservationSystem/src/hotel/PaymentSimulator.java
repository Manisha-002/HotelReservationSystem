package hotel;

import java.util.Random;
import java.util.Scanner;

// Simulates a payment gateway (no real transactions - for demo purposes)
public class PaymentSimulator {

    private static final Random RANDOM = new Random();

    public static PaymentResult process(Scanner sc, double amount) {
        System.out.println("\n----- PAYMENT SIMULATION -----");
        System.out.printf("Amount payable: Rs.%.2f%n", amount);
        System.out.println("Choose payment method: 1. Card  2. UPI  3. Net Banking");
        System.out.print("Enter choice: ");
        String choice = sc.nextLine().trim();

        String method = switch (choice) {
            case "1" -> "CARD";
            case "2" -> "UPI";
            case "3" -> "NETBANKING";
            default -> "UNKNOWN";
        };

        System.out.println("Processing payment via " + method + " ...");
        try {
            Thread.sleep(400); // simulate processing delay
        } catch (InterruptedException ignored) {
        }

        // Simulate ~95% success rate
        boolean success = RANDOM.nextInt(100) < 95;
        String txnId = "TXN" + System.currentTimeMillis() % 1000000;

        if (success) {
            System.out.println("Payment SUCCESSFUL. Transaction ID: " + txnId);
            return new PaymentResult(true, txnId);
        } else {
            System.out.println("Payment FAILED. Please try again.");
            return new PaymentResult(false, "FAILED");
        }
    }

    public record PaymentResult(boolean success, String reference) {
    }
}
