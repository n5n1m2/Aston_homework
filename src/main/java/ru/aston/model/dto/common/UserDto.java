package ru.aston.model.dto.common;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDto {
    @NotEmpty(message = "name don't should be empty")
    @Length(min = 1, max = 60)
    private String name;
    @NotEmpty(message = "email cannot be blank")
    @Email(message = "enter valid email")
    @Length(min = 1, max = 60)
    private String email;
    @NotNull(message = "age cannot be null")
    private Short age;
}
