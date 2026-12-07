package ru.aston.integrationTests;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.service.EmailService;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.mail.host=127.0.0.1",
                "spring.mail.port=3025",
                "ru.aston.mail.sender=" + EmailServiceIntegrationTests.SENDER,
                "ru.aston.mail.site=" + EmailServiceIntegrationTests.SITE
        })
public class EmailServiceIntegrationTests {

    static final String SENDER = "noreply@example.com";
    static final String SITE = "example.com";
    private static final String RECIPIENT = "user@example.com";

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);

    @Autowired
    private EmailService emailService;

    @Test
    void sendEmailAboutUserCreate_shouldSendCreationEmail() throws MessagingException, IOException {
        emailService.sendEmailAboutUserCreate(user());

        assertSingleEmail(
                "Account has been created",
                "Здравствуйте! Ваш аккаунт на сайте example.com был успешно создан");
    }

    @Test
    void sendEmailAboutUserDelete_shouldSendDeletionEmail() throws MessagingException, IOException {
        emailService.sendEmailAboutUserDelete(user());

        assertSingleEmail(
                "Your account has been deleted",
                "Здравствуйте! Ваш аккаунт был удалён.");
    }

    private UserDtoFull user() {
        return UserDtoFull.builder()
                .email(RECIPIENT)
                .build();
    }

    private void assertSingleEmail(String subject, String text) throws MessagingException, IOException {
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);

        MimeMessage message = messages[0];
        assertEquals(1, message.getFrom().length);
        assertEquals(SENDER, message.getFrom()[0].toString());
        assertEquals(1, message.getAllRecipients().length);
        assertEquals(RECIPIENT, message.getRecipients(Message.RecipientType.TO)[0].toString());
        assertEquals(subject, message.getSubject());
        assertEquals(text, message.getContent().toString().trim());
    }
}
