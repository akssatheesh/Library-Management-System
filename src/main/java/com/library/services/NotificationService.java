package com.library.services;

import com.library.dao.NotificationDAO;
import com.library.modules.Notification;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class NotificationService {
    private final NotificationDAO notificationDAO;

    public NotificationService(Connection connection) {
        this.notificationDAO = new NotificationDAO(connection);
    }

    public void sendNotification(int userId, String message) {
        Notification notification = new Notification(userId, message);
        try {
            notificationDAO.addNotification(notification);
        } catch (SQLException e) {
            System.out.println("Failed to send notification: " + e.getMessage());
        }
    }

    public Notification getNotificationById(int notificationId) {
        try {
            return notificationDAO.getNotificationById(notificationId);
        } catch (SQLException e) {
            System.out.println("Error fetching notification: " + e.getMessage());
            return null;
        }
    }

    public List<Notification> getNotificationsByUserId(int userId) {
        try {
            return notificationDAO.getNotificationsByUserId(userId);
        } catch (SQLException e) {
            System.out.println("Error fetching notifications for user: " + e.getMessage());
            return null;
        }
    }

    public List<Notification> getAllNotifications() {
        try {
            return notificationDAO.getAllNotifications();
        } catch (SQLException e) {
            System.out.println("Error fetching all notifications: " + e.getMessage());
            return null;
        }
    }

    public boolean deleteNotification(int notificationId) {
        try {
            notificationDAO.deleteNotification(notificationId);
            return true; // Indicate success
        } catch (SQLException e) {
            System.out.println("Error deleting notification: " + e.getMessage());
            return false; // Indicate failure
        }
    }

}
