package org.example.Repository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data  // Lombok: геттеры, сеттеры
public class RegisterRequest {

    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный email адрес")
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, max = 20, message = "Пароль должен быть от 6 до 20 символов")
    private String password;

    @NotBlank(message = "Никнейм не может быть пустым")
    @Size(min = 3, max = 20, message = "Никнейм должен быть от 3 до 20 символов")
    private String nickname;

    // Конструкторы, геттеры и сеттеры создаются автоматически благодаря @Data
}