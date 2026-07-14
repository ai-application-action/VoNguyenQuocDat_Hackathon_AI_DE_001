package refactoring;

import refactoring.model.Cart;
import refactoring.model.Item;
import refactoring.model.Order;
import refactoring.model.User;
import refactoring.notification.NotificationService;
import refactoring.strategy.PaymentStrategy;
import refactoring.strategy.PaymentStrategyFactory;
import refactoring.strategy.VoucherStrategy;
import refactoring.strategy.VoucherStrategyFactory;

public class OrderService {
    
    private final NotificationService notificationService;

    /**
     * Dependency Inversion Principle (DIP):
     * Instead of hardcoding EmailNotificationService, we inject the abstraction NotificationService.
     */
    public OrderService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        // 1. Guard clause: Validate user status
        if (user.getStatus() != 1) {
            throw new RuntimeException("User locked");
        }

        // 2. Calculate initial base total
        double baseTotal = calculateBaseTotal(cart);

        // 3. Resolve and apply voucher calculation strategy (OCP)
        VoucherStrategy voucherStrategy = VoucherStrategyFactory.getVoucherStrategy(voucherCode);
        double finalTotal = voucherStrategy.applyVoucher(baseTotal);

        // 4. Resolve and process payment strategy (OCP)
        PaymentStrategy paymentStrategy = PaymentStrategyFactory.getPaymentStrategy(paymentMethod);
        paymentStrategy.processPayment(finalTotal);

        // 5. Send order notification (DIP/OCP)
        notificationService.sendNotification(user, "SUCCESS with total amount: " + finalTotal);

        return new Order(user, finalTotal, "SUCCESS");
    }

    private double calculateBaseTotal(Cart cart) {
        double total = 0;
        for (Item item : cart.getItems()) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }
}
