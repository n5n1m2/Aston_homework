package ru.aston.service;

import ru.aston.dto.common.UserDtoFull;

public interface EmailService {
    void sendEmailAboutUserCreate(UserDtoFull dto);

    void  sendEmailAboutUserDelete(UserDtoFull dto);
}
