package ru.aston.dto.inner;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ru.aston.dto.common.UserDtoFull;

@AllArgsConstructor
@Getter
@Setter
public class UserCreateEvent {
    private UserDtoFull user;
}
