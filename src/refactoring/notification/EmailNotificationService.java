package refactoring.notification;

import refactoring.model.User;

public class EmailNotificationService implements NotificationService {
    @Override
    public void sendNotification(User user, String message) {
        System.out.println("Sending email to " + user.getEmail() + " about order details: " + message);
    }
}
