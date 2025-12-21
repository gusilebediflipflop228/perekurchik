package org.example.DTO;

import lombok.Data;
import org.example.entity.Enums.BreakStatus;
import org.example.entity.Enums.BreakType;

import java.time.LocalDateTime;

@Data
public class BreakResponse {
    private Long id;
    private String description;
    private BreakType type;
    private BreakStatus status;
    private LocalDateTime startTime;
    private LocalDateTime createdAt;
    private UserShortResponse creator;
    private int participantsCount;
    private boolean isParticipant; // Участвует ли текущий пользователь
}