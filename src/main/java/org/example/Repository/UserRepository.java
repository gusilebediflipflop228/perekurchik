package org.example.Repository;

import org.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

// @Repository — помечаем, что это компонент Spring для работы с БД
// Наследуемся от JpaRepository<User, Long>:
// User — тип сущности
// Long — тип первичного ключа

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByNickname(String nickname);

    // Добавляем метод для поиска по email и возвращения User
    default User getUserByEmail(String email) {
        return findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }
}