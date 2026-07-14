package refactoring.notification;

import refactoring.model.User;

public interface NotificationService {
    void sendNotification(User user, String message);
}
