package org.example.Service;

import org.example.DTO.NotificationResponse;
import org.example.Repository.NotificationRepository;
import org.example.entity.Enums.Notification;
import org.example.entity.User;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Создать уведомление
    public void createNotification(User user, String message, Long relatedBreakId) {
        Notification notification = new Notification(user, message, relatedBreakId);
        notificationRepository.save(notification);
    }

    // Получить уведомления пользователя
    public List<NotificationResponse> getUserNotifications(Long userId) {
        List<Notification> notifications =
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        return notifications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Пометить как прочитанное
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Уведомление не найдено"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("Нельзя изменить чужое уведомление");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    // Преобразование сущности в DTO
    private NotificationResponse convertToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setMessage(notification.getMessage());
        response.setRead(notification.isRead());
        response.setCreatedAt(notification.getCreatedAt());
        response.setRelatedBreakId(notification.getRelatedBreakId());
        return response;
    }
}