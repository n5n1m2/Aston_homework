package ru.aston.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.aston.dto.inner.UserCreateEvent;
import ru.aston.dto.inner.UserDeleteEvent;
import ru.aston.service.EmailService;

@RequiredArgsConstructor
@Component
public class KafkaMailListener {
    private final EmailService emailService;

    @KafkaListener(topics = "user-created")
    public void userCreateEventListener(UserCreateEvent event) {
        emailService.sendEmailAboutUserCreate(event.getUser());
    }

    @KafkaListener(topics = "user-delete")
    public void userDeleteEventListener(UserDeleteEvent event) {
        emailService.sendEmailAboutUserDelete(event.getUser());
    }
}
