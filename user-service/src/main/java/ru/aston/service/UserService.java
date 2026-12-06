package ru.aston.service;

import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;

public interface UserService {
    UserDtoFull createUser(UserDto user);

    UserDto updateUser(UserDto user, Long id);

    UserDtoFull findUserById(Long id);

    UserDtoFull findUserByEmail(String email);

    void deleteUserById(Long id);
}
