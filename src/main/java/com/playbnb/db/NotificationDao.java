package com.playbnb.db;

import com.playbnb.domain.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {

    public int insert(Notification n) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO notifications(recipient_id,recipient_role,message,sent_at,is_read) " +
                 "VALUES (?,?,?,?,?)", new String[]{"notification_id"})) {
            ps.setInt(1, n.getRecipientId());
            ps.setString(2, n.getRecipientRole());
            ps.setString(3, n.getMessage());
            ps.setObject(4, n.getSentAt());
            ps.setInt(5, n.isRead() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { n.setNotificationId(rs.getInt(1)); return n.getNotificationId(); }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return -1;
    }

    public List<Notification> findForUser(int userId) {
        List<Notification> list = new ArrayList<>();
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement(
            		 "SELECT TOP 50 * FROM notifications WHERE recipient_id=? ORDER BY sent_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setNotificationId(rs.getInt("notification_id"));
                    n.setRecipientId(rs.getInt("recipient_id"));
                    n.setRecipientRole(rs.getString("recipient_role"));
                    n.setMessage(rs.getString("message"));
                    n.setSentAt(rs.getObject("sent_at", java.time.LocalDateTime.class));
                    n.setRead(rs.getBoolean("is_read"));
                    list.add(n);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public void markRead(int id) {
        try (Connection c = Database.get().open();
             PreparedStatement ps = c.prepareStatement("UPDATE notifications SET is_read=1 WHERE notification_id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
