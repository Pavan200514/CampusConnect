package com.campusconnect.controller;


import com.campusconnect.entity.Notification;
import com.campusconnect.service.NotificationService;
import io.jsonwebtoken.security.PublicJwkBuilder;
import org.aspectj.weaver.ast.Not;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.campusconnect.dto.NotificationResponse;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/notifications")
@SecurityRequirement(name="bearerAuth")
public class NotificationController {
    private final NotificationService notificationService;
    public NotificationController(NotificationService notificationService){
        this.notificationService=notificationService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('STUDENT','STAFF','ADMIN')")
    public List<NotificationResponse> getMyNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.getMyNotifications(
                userDetails.getUsername());
    }


    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('STUDENT','STAFF','ADMIN')")
    public List<NotificationResponse> getUnreadNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.getUnreadNotifications(
                userDetails.getUsername());
    }


    @PutMapping("/{notificationId}/read")
    @PreAuthorize("hasAnyRole('STUDENT','STAFF','ADMIN')")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return notificationService.markAsRead(
                notificationId, userDetails.getUsername());
    }

}
