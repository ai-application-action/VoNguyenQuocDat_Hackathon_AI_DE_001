package refactoring.strategy;

import java.util.HashMap;
import java.util.Map;

public class PaymentStrategyFactory {
    private static final Map<String, PaymentStrategy> strategies = new HashMap<>();

    static {
        strategies.put("MOMO", new MomoPaymentStrategy());
        strategies.put("VNPAY", new VnPayPaymentStrategy());
    }

    public static PaymentStrategy getPaymentStrategy(String paymentMethod) {
        if (paymentMethod == null) {
            throw new RuntimeException("Payment method cannot be null");
        }
        PaymentStrategy strategy = strategies.get(paymentMethod.toUpperCase());
        if (strategy == null) {
            throw new RuntimeException("Payment not supported: " + paymentMethod);
        }
        return strategy;
    }

    /**
     * Registers a new payment strategy.
     * This makes the system open for extension without modifying this class.
     */
    public static void register(String paymentMethod, PaymentStrategy strategy) {
        strategies.put(paymentMethod.toUpperCase(), strategy);
    }
}
