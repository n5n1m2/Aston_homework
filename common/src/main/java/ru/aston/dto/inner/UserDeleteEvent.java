package ru.aston.dto.inner;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ru.aston.dto.common.UserDtoFull;

import java.time.Instant;

@AllArgsConstructor
@Getter
@Setter
public class UserDeleteEvent {
    private Instant time;
    private UserDtoFull user;
}
