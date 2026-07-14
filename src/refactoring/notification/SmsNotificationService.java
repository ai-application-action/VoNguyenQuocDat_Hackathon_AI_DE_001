package refactoring.notification;

import refactoring.model.User;

public class SmsNotificationService implements NotificationService {
    @Override
    public void sendNotification(User user, String message) {
        System.out.println("Sending SMS to user " + user.getEmail() + " details: " + message);
    }
}
