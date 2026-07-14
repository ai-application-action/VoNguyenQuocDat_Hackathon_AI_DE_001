package refactoring.strategy;

public class MomoPaymentStrategy implements PaymentStrategy {
    @Override
    public void processPayment(double amount) {
        System.out.println("Connecting to Momo API to pay " + amount + "...");
    }
}
