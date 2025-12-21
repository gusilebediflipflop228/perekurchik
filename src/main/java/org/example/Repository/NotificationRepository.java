package org.example.Repository;

import org.example.entity.Enums.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Найти уведомления пользователя
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Найти непрочитанные уведомления
    List<Notification> findByUserIdAndIsReadFalse(Long userId);

    // Количество непрочитанных
    Long countByUserIdAndIsReadFalse(Long userId);
}