package org.example.Repository;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor  // Lombok: создаст конструктор со всеми полями
public class AuthResponse {

    private String token;       // JWT токен для аутентификации
    private Long userId;        // ID пользователя в БД
    private String nickname;    // Никнейм пользователя
    private String role;        // Роль (USER/ADMIN)

    // Конструктор создаётся автоматически благодаря @AllArgsConstructor
}