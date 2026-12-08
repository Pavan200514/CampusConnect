

package com.campusconnect.service;

import com.campusconnect.entity.Notification;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.NotificationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.MailSendException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void sendNotificationSuccessfully() {

        User user = new User();
        user.setEmail("staff@gmail.com");

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.sendNotification(
                user,
                "New Complaint Assigned",
                "A complaint has been assigned to you.",
                "ASSIGNMENT"
        );

        assertNotNull(result);
        assertEquals(user, result.getUser());
        assertEquals("New Complaint Assigned", result.getTitle());
        assertEquals("ASSIGNMENT", result.getNotificationType());

        verify(notificationRepository).save(any(Notification.class));

        verify(emailService).sendEmail(
                "staff@gmail.com",
                "New Complaint Assigned",
                "A complaint has been assigned to you."
        );
    }

    @Test
    void notificationIsSavedEvenWhenEmailFails() {

        User user = new User();
        user.setEmail("staff@gmail.com");

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        doThrow(new MailSendException("Email failed"))
                .when(emailService)
                .sendEmail(anyString(), anyString(), anyString());

        Notification result = notificationService.sendNotification(
                user, "Test", "Test message", "GENERAL"
        );

        assertNotNull(result);
        assertEquals("Test", result.getTitle());

        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void getMyNotificationsSuccessfully() {

        Notification notification = new Notification();
        notification.setTitle("Complaint Assigned");
        notification.setMessage("Your complaint was assigned.");
        notification.setNotificationType("ASSIGNMENT");

        when(notificationRepository
                .findByUserEmailOrderByCreatedAtDesc("staff@gmail.com"))
                .thenReturn(List.of(notification));

        var result = notificationService.getMyNotifications("staff@gmail.com");

        assertEquals(1, result.size());
        assertEquals("Complaint Assigned", result.get(0).getTitle());
    }

    @Test
    void getUnreadNotificationsSuccessfully() {

        Notification notification = new Notification();
        notification.setTitle("New Update");
        notification.setRead(false);

        when(notificationRepository
                .findByUserEmailAndIsReadFalseOrderByCreatedAtDesc("staff@gmail.com"))
                .thenReturn(List.of(notification));

        var result = notificationService.getUnreadNotifications("staff@gmail.com");

        assertEquals(1, result.size());
        assertEquals("New Update", result.get(0).getTitle());
        assertFalse(result.get(0).isRead());
    }

    @Test
    void markNotificationAsReadSuccessfully() {

        User user = new User();
        user.setEmail("staff@gmail.com");

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle("Complaint Assigned");
        notification.setMessage("Please check your complaint.");
        notification.setNotificationType("ASSIGNMENT");

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        when(notificationRepository.save(notification))
                .thenReturn(notification);

        var result = notificationService.markAsRead(
                1L, "staff@gmail.com"
        );

        assertTrue(notification.isRead());
        assertEquals("Complaint Assigned", result.getTitle());

        verify(notificationRepository).save(notification);
    }

    @Test
    void markNotificationAsReadFailsWhenNotificationNotFound() {

        when(notificationRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.markAsRead(
                        999L, "staff@gmail.com"
                )
        );

        verify(notificationRepository, never())
                .save(any(Notification.class));
    }
}
