
package com.campusconnect.service;

import com.campusconnect.dto.NotificationResponse;
import com.campusconnect.entity.Notification;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    private final EmailService emailService;
    public NotificationService(NotificationRepository notificationRepository,
                               EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService=emailService;
    }

    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }


    public Notification sendNotification(
            User user,
            String title,
            String message,
            String notificationType) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);

        // Save in-app notification first
        Notification savedNotification =
                notificationRepository.save(notification);

        // Send email separately
        try {
            emailService.sendEmail(
                    user.getEmail(),
                    title,
                    message
            );
        } catch (org.springframework.mail.MailException e) {
            System.err.println("Email sending failed: " + e.getMessage());
        }

        return savedNotification;
    }

    public List<NotificationResponse> getMyNotifications(String email) {
        return notificationRepository
                .findByUserEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public List<NotificationResponse> getUnreadNotifications(String email) {
        return notificationRepository
                .findByUserEmailAndIsReadFalseOrderByCreatedAtDesc(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional
    public NotificationResponse markAsRead(Long notificationId, String email) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getEmail().equals(email)) {
            throw new IllegalArgumentException("You cannot access this notification");
        }

        notification.setRead(true);

        Notification savedNotification = notificationRepository.save(notification);

        return mapToResponse(savedNotification);
    }
    public NotificationResponse mapToResponse(Notification notification) {

        NotificationResponse response = new NotificationResponse();

        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setNotificationType(notification.getNotificationType());
        response.setRead(notification.isRead());
        response.setCreatedAt(notification.getCreatedAt());
        response.setReadAt(notification.getReadAt());

        return response;
    }
}