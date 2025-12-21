package org.example.Service;

import org.example.Repository.AuthResponse;
import org.example.Repository.LoginRequest;
import org.example.Repository.RegisterRequest;
import org.example.Repository.UserRepository;
import org.example.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        // 1. Проверяем, не занят ли email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email уже занят");
        }

        // 2. Проверяем, не занят ли nickname
        if (userRepository.existsByNickname(request.getNickname())) {
            throw new RuntimeException("Никнейм уже занят");
        }

        // 3. Хэшируем пароль
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // 4. Создаём нового пользователя
        User newUser = new User(
                request.getEmail(),
                hashedPassword,
                request.getNickname()
        );

        // 5. Сохраняем в БД
        User savedUser = userRepository.save(newUser);

        // 6. Возвращаем ответ БЕЗ JWT
        return new AuthResponse(
                "NO-TOKEN",  // Заглушка вместо токена
                savedUser.getId(),
                savedUser.getNickname(),
                savedUser.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        // 1. Ищем пользователя по email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 2. Проверяем пароль
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Неверный пароль");
        }

        // 3. Возвращаем ответ БЕЗ JWT
        return new AuthResponse(
                "NO-TOKEN",  // Заглушка вместо токена
                user.getId(),
                user.getNickname(),
                user.getRole().name()
        );
    }
}