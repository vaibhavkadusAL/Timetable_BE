package com.amsa.timetable.controller;

import com.amsa.timetable.entity.Notification;
import com.amsa.timetable.entity.User;
import com.amsa.timetable.repository.UserRepository;
import com.amsa.timetable.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping({"", "/my"})
    public ResponseEntity<List<Notification>> getMyNotifications(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(notificationService.getNotificationsForUser(user.getRole(), user.getId()));
    }

    @RequestMapping(value = "/{id}/read", method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Authenticated user not found."));
        notificationService.markAsRead(id, user);
        return ResponseEntity.noContent().build();
    }

    @RequestMapping(value = {"/mark-all-read", "/read-all"}, method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseEntity<Void> markAllAsRead(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null) {
            notificationService.markAllAsRead(user.getRole(), user.getId());
        }
        return ResponseEntity.noContent().build();
    }
}
