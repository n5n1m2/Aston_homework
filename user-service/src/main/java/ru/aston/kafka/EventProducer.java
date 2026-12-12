package ru.aston.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.aston.dto.inner.UserCreateEvent;
import ru.aston.dto.inner.UserDeleteEvent;

@Component
@RequiredArgsConstructor
@Async
public class EventProducer {
    private final KafkaTemplate<String, Object> producer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserCreated(UserCreateEvent event) {
        producer.send("user-created", event.getUser().getCreatedAt().toString(), event.getUser());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDelete(UserDeleteEvent event) {
        producer.send("user-delete", event.getTime().toString(), event.getUser());
    }
}
