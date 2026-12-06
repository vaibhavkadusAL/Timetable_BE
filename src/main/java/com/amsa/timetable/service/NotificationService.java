package com.amsa.timetable.service;

import com.amsa.timetable.entity.Notification;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
    public void markAsRead(Long id, User actingUser) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found."));

        boolean targetedToUser = n.getTargetUserId() != null && n.getTargetUserId().equals(actingUser.getId());
        boolean targetedToRole = n.getTargetUserId() == null && n.getTargetRole() != null
                && ("ALL".equalsIgnoreCase(n.getTargetRole()) || n.getTargetRole().equalsIgnoreCase(actingUser.getRole()));

        if (!targetedToUser && !targetedToRole) {
            throw new AccessDeniedException("You are not authorized to modify this notification.");
        }

        n.setRead(true);
        notificationRepository.save(n);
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
