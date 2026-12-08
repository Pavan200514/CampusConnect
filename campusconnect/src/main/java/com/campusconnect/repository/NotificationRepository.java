package com.campusconnect.repository;

import com.campusconnect.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findByUserEmailOrderByCreatedAtDesc(
            String email);

    List<Notification> findByUserEmailAndIsReadFalseOrderByCreatedAtDesc(
            String email);
}
