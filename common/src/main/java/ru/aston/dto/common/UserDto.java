package ru.aston.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Schema(description = "Данные пользователя для создания и обновления")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDto {
    @Schema(description = "Имя пользователя", example = "Иван", minLength = 1, maxLength = 60)
    @NotEmpty(message = "name don't should be empty")
    @Length(min = 1, max = 60)
    private String name;

    @Schema(description = "Уникальный email", example = "ivan@example.com", minLength = 1, maxLength = 60)
    @NotEmpty(message = "email cannot be blank")
    @Email(message = "enter valid email")
    @Length(min = 1, max = 60)
    private String email;

    @Schema(description = "Возраст", example = "30")
    @NotNull(message = "age cannot be null")
    private Short age;
}
