package org.example.Service;


import org.example.DTO.BreakResponse;
import org.example.DTO.CreateBreakRequest;
import org.example.DTO.UserShortResponse;
import org.example.Repository.BreakRepository;
import org.example.entity.Enums.BreakStatus;
import org.example.entity.SmokeBreak;
import org.example.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BreakService {

    private final BreakRepository breakRepository;
    private final NotificationService notificationService;

    public BreakService(BreakRepository breakRepository,
                        NotificationService notificationService) {
        this.breakRepository = breakRepository;
        this.notificationService = notificationService;
    }

    // Создать перекур
    @Transactional
    public SmokeBreak createBreak(CreateBreakRequest request, User creator) {
        SmokeBreak smokeBreak = new SmokeBreak();
        smokeBreak.setDescription(request.getDescription());
        smokeBreak.setType(request.getType());
        smokeBreak.setStartTime(request.getStartTime());
        smokeBreak.setCreator(creator);
        smokeBreak.getParticipants().add(creator); // Создатель автоматически участник

        SmokeBreak savedBreak = breakRepository.save(smokeBreak);

        // Отправляем уведомление создателю
        notificationService.createNotification(
                creator,
                "Вы создали перекур: " + request.getDescription(),
                savedBreak.getId()
        );

        return savedBreak;
    }

    // Получить все активные перекуры
    public List<BreakResponse> getAllActiveBreaks(User currentUser) {
        List<SmokeBreak> breaks = breakRepository.findByStatus(BreakStatus.ACTIVE);

        return breaks.stream()
                .map(breakEntity -> convertToResponse(breakEntity, currentUser))
                .collect(Collectors.toList());
    }

    // Присоединиться к перекуру
    @Transactional
    public void joinBreak(Long breakId, User user) {
        SmokeBreak smokeBreak = breakRepository.findById(breakId)
                .orElseThrow(() -> new RuntimeException("Перекур не найден"));

        if (!smokeBreak.isActive()) {
            throw new RuntimeException("Перекур уже завершён или отменён");
        }

        if (smokeBreak.getParticipants().contains(user)) {
            throw new RuntimeException("Вы уже участник этого перекура");
        }

        smokeBreak.getParticipants().add(user);
        breakRepository.save(smokeBreak);

        // Уведомление создателю перекура
        notificationService.createNotification(
                smokeBreak.getCreator(),
                user.getNickname() + " присоединился к вашему перекуру",
                smokeBreak.getId()
        );

        // Уведомление участнику
        notificationService.createNotification(
                user,
                "Вы присоединились к перекуру: " + smokeBreak.getDescription(),
                smokeBreak.getId()
        );
    }

    // Покинуть перекур
    @Transactional
    public void leaveBreak(Long breakId, User user) {
        SmokeBreak smokeBreak = breakRepository.findById(breakId)
                .orElseThrow(() -> new RuntimeException("Перекур не найден"));

        if (!smokeBreak.getParticipants().contains(user)) {
            throw new RuntimeException("Вы не участник этого перекура");
        }

        smokeBreak.getParticipants().remove(user);
        breakRepository.save(smokeBreak);

        // Если участников не осталось, завершаем перекур
        if (smokeBreak.getParticipants().isEmpty()) {
            smokeBreak.setStatus(BreakStatus.FINISHED);
            breakRepository.save(smokeBreak);
        }
    }

    // Преобразование сущности в DTO
    private BreakResponse convertToResponse(SmokeBreak smokeBreak, User currentUser) {
        BreakResponse response = new BreakResponse();
        response.setId(smokeBreak.getId());
        response.setDescription(smokeBreak.getDescription());
        response.setType(smokeBreak.getType());
        response.setStatus(smokeBreak.getStatus());
        response.setStartTime(smokeBreak.getStartTime());
        response.setCreatedAt(smokeBreak.getCreatedAt());

        // Информация о создателе
        UserShortResponse creatorResponse = new UserShortResponse();
        creatorResponse.setId(smokeBreak.getCreator().getId());
        creatorResponse.setNickname(smokeBreak.getCreator().getNickname());
        response.setCreator(creatorResponse);

        // Количество участников
        response.setParticipantsCount(smokeBreak.getParticipants().size());

        // Проверяем, участник ли текущий пользователь
        response.setParticipant(smokeBreak.getParticipants().contains(currentUser));

        return response;
    }
}