package com.amsa.timetable.repository;

import com.amsa.timetable.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop50ByOrderByCreatedAtDesc();
    List<Notification> findByTargetRoleInOrTargetUserIdOrderByCreatedAtDesc(List<String> roles, Long targetUserId);
    long countByTargetRoleInAndIsReadFalse(List<String> roles);
}
