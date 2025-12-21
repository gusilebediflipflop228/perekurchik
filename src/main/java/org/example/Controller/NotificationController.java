package org.example.Controller;


import org.example.DTO.NotificationResponse;
import org.example.Repository.UserRepository;
import org.example.Service.NotificationService;
import org.example.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService,
                                  UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    private User getTestUser() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            User testUser = new User("test@mail.com", "$2a$10$testhash", "testuser");
            return userRepository.save(testUser);
        }
        return users.get(0);
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications() {
        User testUser = getTestUser();
        List<NotificationResponse> notifications =
                notificationService.getUserNotifications(testUser.getId());

        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable Long id) {
        User testUser = getTestUser();
        notificationService.markAsRead(id, testUser.getId());
        return ResponseEntity.ok("Уведомление помечено как прочитанное");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotification(@PathVariable Long id) {
        return ResponseEntity.ok("Уведомление удалено (заглушка)");
    }
}