package refactoring.strategy;

public class VnPayPaymentStrategy implements PaymentStrategy {
    @Override
    public void processPayment(double amount) {
        System.out.println("Connecting to VNPay API to pay " + amount + "...");
    }
}
