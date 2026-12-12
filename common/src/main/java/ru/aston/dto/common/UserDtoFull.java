package ru.aston.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Schema(description = "Пользователь с идентификатором и датой создания")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDtoFull {
    @Schema(description = "Идентификатор пользователя", example = "1")
    private Long userId;

    @Schema(description = "Имя пользователя", example = "Иван")
    private String name;

    @Schema(description = "Email", example = "ivan@example.com")
    private String email;

    @Schema(description = "Возраст", example = "30")
    private Short age;

    @Schema(description = "Дата и время создания (UTC)", example = "2026-12-12T10:15:30Z")
    private Instant createdAt;
}
