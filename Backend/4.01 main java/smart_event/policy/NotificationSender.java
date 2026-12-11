package smart_event.policy;

import smart_event.model.Notification;

/** Delivers a notification. Returns true when delivery succeeded. */
public interface NotificationSender {
    boolean send(Notification notification);

    static NotificationSender inApp() { return new InAppSender(); }
}
