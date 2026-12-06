package ru.aston.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.aston.dto.common.UserDtoFull;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSenderService;
    @Value("${ru.aston.mail.sender}")
    private String mailSender;
    @Value("${ru.aston.mail.site}")
    private String site;

    @Override
    public void sendEmailAboutUserCreate(UserDtoFull dto) {
        sendMail(dto.getEmail(), "Account has been created",
                String.format("Здравствуйте! Ваш аккаунт на сайте %s был успешно создан", site));
    }

    @Override
    public void sendEmailAboutUserDelete(UserDtoFull dto) {
        sendMail(dto.getEmail(), "Your account has been deleted", "Здравствуйте! Ваш аккаунт был удалён.");
    }

    private void sendMail(String mail, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailSender);
        message.setTo(mail);
        message.setSubject(subject);
        message.setText(text);
        mailSenderService.send(message);
    }
}
