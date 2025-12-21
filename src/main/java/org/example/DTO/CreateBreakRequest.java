package org.example.DTO;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.entity.Enums.BreakType;

import java.time.LocalDateTime;

@Data
public class CreateBreakRequest {

    @NotBlank(message = "Описание не может быть пустым")
    private String description;

    @NotNull(message = "Тип перекура обязателен")
    private BreakType type;

    @Future(message = "Время начала должно быть в будущем")
    private LocalDateTime startTime;
}