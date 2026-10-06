package com.amsa.timetable.service;

import com.amsa.timetable.entity.Notification;
import com.amsa.timetable.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(String title, String message, String type, String targetRole, Long targetUserId) {
        Notification notification = new Notification(title, message, type, targetRole, targetUserId);
        return notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForUser(String role, Long userId) {
        List<String> roles = List.of("ALL", role);
        return notificationRepository.findByTargetRoleInOrTargetUserIdOrderByCreatedAtDesc(roles, userId);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional
    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllAsRead(String role, Long userId) {
        List<Notification> list = getNotificationsForUser(role, userId);
        for (Notification n : list) {
            n.setRead(true);
        }
        notificationRepository.saveAll(list);
    }
}
