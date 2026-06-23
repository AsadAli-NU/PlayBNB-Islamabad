package com.playbnb.service;

import com.playbnb.db.NotificationDao;
import com.playbnb.domain.Notification;

import java.util.ArrayList;
import java.util.List;

/**
 * GoF Observer + GRASP Pure Fabrication: services publish booking/review events here,
 * and registered listeners (UI badge, sound, etc.) react. Also persists notifications.
 */
public class NotificationService {

    public interface Listener { void onNotification(Notification n); }

    private final NotificationDao dao;
    private final List<Listener> listeners = new ArrayList<>();

    public NotificationService(NotificationDao dao) { this.dao = dao; }

    public void addListener(Listener l) { listeners.add(l); }
    public void removeListener(Listener l) { listeners.remove(l); }

    public Notification notify(int recipientId, String role, String message) {
        Notification n = new Notification(recipientId, role, message);
        dao.insert(n);
        for (Listener l : listeners) l.onNotification(n);
        return n;
    }

    public List<Notification> inbox(int userId) { return dao.findForUser(userId); }
    public void markRead(int notificationId) { dao.markRead(notificationId); }

    public int unreadCount(int userId) {
        int n = 0;
        for (Notification x : inbox(userId)) if (!x.isRead()) n++;
        return n;
    }

    public void markAllRead(int userId) {
        for (Notification x : inbox(userId)) if (!x.isRead()) markRead(x.getNotificationId());
    }
}
