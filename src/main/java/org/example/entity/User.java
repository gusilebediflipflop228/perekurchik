package org.example.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Enums.Role;

@Entity                     // Помечаем, что это сущность JPA (будет таблица в БД)
@Table(name = "users")      // Название таблицы в базе данных
@Data                       // Lombok: автоматически создаёт геттеры, сеттеры, toString и т.д.
@NoArgsConstructor          // Lombok: создаёт пустой конструктор (нужен для JPA)
public class User {

    @Id                     // Поле является первичным ключом
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Автоинкремент в БД
    private Long id;

    @Column(unique = true, nullable = false)  // Email должен быть уникальным и не пустым
    private String email;

    @Column(nullable = false)                 // Хэш пароля обязателен
    private String passwordHash;

    @Column(unique = true, nullable = false)  // Никнейм тоже уникальный
    private String nickname;

    @Enumerated(EnumType.STRING)              // Храним роль как строку в БД (USER/ADMIN)
    @Column(nullable = false)
    private Role role = Role.USER;            // По умолчанию обычный пользователь

    // Конструктор для ручного создания пользователя (например, при регистрации)
    public User(String email, String passwordHash, String nickname) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        // Роль по умолчанию уже установлена выше
    }
}