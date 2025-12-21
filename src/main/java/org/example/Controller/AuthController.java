package org.example.Controller;
import jakarta.validation.Valid;
import org.example.Repository.AuthResponse;
import org.example.Repository.LoginRequest;
import org.example.Repository.RegisterRequest;
import org.example.Service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// @RestController - помечаем, что это REST-контроллер (возвращает JSON)
// @RequestMapping("/api/auth") - все эндпоинты будут начинаться с /api/auth
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Внедряем зависимость AuthService (будет создан позже)
    private final AuthService authService;

    // Конструктор для dependency injection (лучше, чем @Autowired)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Регистрация нового пользователя
    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        // @Valid - включает валидацию полей DTO (проверка email, длины пароля и т.д.)
        // @RequestBody - берём JSON из тела запроса и преобразуем в RegisterRequest

        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response); // HTTP 200 OK с JSON ответом
    }

    // Вход существующего пользователя
    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    // Простой эндпоинт для проверки, что сервер работает
    // GET /api/auth/health
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("CloudTalk API is running! 🚬");
    }

    // Обработчик исключений для валидации
    // Ловит ошибки валидации (@NotBlank, @Email и т.д.)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleValidationExceptions(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Ошибка: " + ex.getMessage());
    }
}