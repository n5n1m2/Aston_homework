package ru.aston.model.dto.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDtoFull {
    private Long userId;
    private String name;
    private String email;
    private Short age;
    private Instant createdAt;
}
