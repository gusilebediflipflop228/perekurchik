package org.example.Controller;
import jakarta.validation.Valid;
import org.example.DTO.BreakResponse;
import org.example.DTO.CreateBreakRequest;
import org.example.DTO.JoinBreakRequest;
import org.example.DTO.UserShortResponse;
import org.example.Repository.BreakRepository;
import org.example.Repository.UserRepository;
import org.example.Service.BreakService;
import org.example.entity.Enums.BreakType;
import org.example.entity.SmokeBreak;
import org.example.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
    @RequestMapping("/api/breaks")
public class BreakController {

    private final BreakService breakService;
    private final UserRepository userRepository;
    private final BreakRepository breakRepository;

    public BreakController(BreakService breakService,
                           UserRepository userRepository,
                           BreakRepository breakRepository) {
        this.breakService = breakService;
        this.userRepository = userRepository;
        this.breakRepository = breakRepository;
    }

    // Вспомогательный метод для получения тестового пользователя
    private User getTestUser() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            // Если нет пользователей, создаём тестового
            User testUser = new User("test@mail.com",
                    "$2a$10$testhash", // любой хэш
                    "testuser");
            return userRepository.save(testUser);
        }
        return users.get(0);
    }

    // Тестовый эндпоинт
    @PostMapping("/test")
    public ResponseEntity<String> testCreateBreak(@RequestBody String rawJson) {
        return ResponseEntity.ok("Получен JSON: " + rawJson);
    }

    // Простой метод создания перекура
    @PostMapping("/simple")
    public ResponseEntity<String> createBreakSimple(@RequestBody Map<String, Object> request) {
        try {
            User testUser = getTestUser();

            // Создаём SmokeBreak вручную
            SmokeBreak smokeBreak = new SmokeBreak();
            smokeBreak.setDescription((String) request.get("description"));
            smokeBreak.setType(BreakType.valueOf(((String) request.get("type")).toUpperCase()));

            // Парсим дату
            String dateStr = (String) request.get("startTime");
            LocalDateTime startTime = LocalDateTime.parse(dateStr);
            smokeBreak.setStartTime(startTime);

            smokeBreak.setCreator(testUser);
            smokeBreak.getParticipants().add(testUser);

            // Сохраняем
            SmokeBreak saved = breakRepository.save(smokeBreak);
            return ResponseEntity.ok("Перекур создан с ID: " + saved.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    // Основной метод создания перекура
    @PostMapping
    public ResponseEntity<BreakResponse> createBreak(@RequestBody CreateBreakRequest request) {
        User testUser = getTestUser();
        SmokeBreak createdBreak = breakService.createBreak(request, testUser);
        BreakResponse response = convertToResponse(createdBreak, testUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Получить все активные перекуры
    @GetMapping
    public ResponseEntity<List<BreakResponse>> getAllActiveBreaks() {
        User testUser = getTestUser();
        List<BreakResponse> breaks = breakService.getAllActiveBreaks(testUser);
        return ResponseEntity.ok(breaks);
    }

    // Присоединиться к перекуру
    @PostMapping("/{breakId}/join")
    public ResponseEntity<String> joinBreak(@PathVariable Long breakId,
                                            @RequestBody(required = false) JoinBreakRequest request) {
        User testUser = getTestUser();
        breakService.joinBreak(breakId, testUser);
        return ResponseEntity.ok("Вы успешно присоединились к перекуру");
    }

    // Покинуть перекур
    @PostMapping("/{breakId}/leave")
    public ResponseEntity<String> leaveBreak(@PathVariable Long breakId) {
        User testUser = getTestUser();
        breakService.leaveBreak(breakId, testUser);
        return ResponseEntity.ok("Вы покинули перекур");
    }

    // Завершить перекур
    @PostMapping("/{breakId}/finish")
    public ResponseEntity<String> finishBreak(@PathVariable Long breakId) {
        return ResponseEntity.ok("Перекур завершён (заглушка)");
    }

    // Метод конвертации
    private BreakResponse convertToResponse(SmokeBreak smokeBreak, User currentUser) {
        BreakResponse response = new BreakResponse();
        response.setId(smokeBreak.getId());
        response.setDescription(smokeBreak.getDescription());
        response.setType(smokeBreak.getType());
        response.setStatus(smokeBreak.getStatus());
        response.setStartTime(smokeBreak.getStartTime());
        response.setCreatedAt(smokeBreak.getCreatedAt());

        UserShortResponse creatorResponse = new UserShortResponse();
        creatorResponse.setId(smokeBreak.getCreator().getId());
        creatorResponse.setNickname(smokeBreak.getCreator().getNickname());
        response.setCreator(creatorResponse);

        response.setParticipantsCount(smokeBreak.getParticipants().size());
        response.setParticipant(smokeBreak.getParticipants().contains(currentUser));

        return response;
    }

    @PostMapping("/{breakId}/join-as/{userId}")
    public ResponseEntity<String> joinAsUser(@PathVariable Long breakId,
                                             @PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        breakService.joinBreak(breakId, user);
        return ResponseEntity.ok("Пользователь " + user.getNickname() + " присоединился");
    }
}