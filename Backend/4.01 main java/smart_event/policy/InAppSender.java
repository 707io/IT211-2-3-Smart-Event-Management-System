package smart_event.policy;

import smart_event.model.Notification;
import smart_event.model.NotificationChannel;

/** Demo sender: prints the message. It handles the in-app channel only. */
final class InAppSender implements NotificationSender {
    @Override public boolean send(Notification notification) {
        if (notification.getChannel() != NotificationChannel.IN_APP) return false;
        System.out.println("In-app notice to " + notification.getRecipient().getFullName()
                + ": " + notification.getMessage());
        return true;
    }
}
