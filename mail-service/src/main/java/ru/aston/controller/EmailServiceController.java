package ru.aston.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.service.EmailService;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("v1/mail")
public class EmailServiceController {

    private final EmailService emailService;

    @PostMapping("/user/create/send")
    public void sendEmailAboutUserCreate(@Valid @RequestBody UserDtoFull dto) {
        emailService.sendEmailAboutUserCreate(dto);
    }

    @PostMapping("/user/delete/send")
    public void sendEmailAboutUserDelete(@Valid @RequestBody UserDtoFull dto) {
        emailService.sendEmailAboutUserDelete(dto);
    }
}
