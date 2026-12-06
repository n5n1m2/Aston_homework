package ru.aston.IntegrationTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.aston.model.User;
import ru.aston.storage.UserRepository;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


public class UserRepositoryIntegrationTests extends PostgreSQL {

    private static final String EMAIL = "email@example.com";
    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");
    private static final Short AGE = 30;

    @Autowired
    private UserRepository userRepository;

    private static User user(String name, String email, Short age) {
        return User.builder()
                .name(name)
                .email(email)
                .age(age)
                .createdAt(CREATED_AT)
                .build();
    }

    @BeforeEach
    void cleanUsers() {
        userRepository.deleteAll();
    }

    @Test
    void save_whenUserIsValid_shouldPersistAllFieldsAndGenerateId() {
        User saved = userRepository.save(user("Ivan", EMAIL, AGE));

        assertNotNull(saved.getUserId());
        User fromDb = userRepository.findById(saved.getUserId()).orElseThrow();
        assertAll(
                () -> assertEquals("Ivan", fromDb.getName()),
                () -> assertEquals(EMAIL, fromDb.getEmail()),
                () -> assertEquals(AGE, fromDb.getAge()),
                () -> assertEquals(CREATED_AT, fromDb.getCreatedAt()));
    }

    @Test
    void save_whenNameAndEmailHaveMaxLength_shouldPersistUser() {
        String name = "x".repeat(60);
        String email = "a".repeat(51) + "@test.com";

        User saved = assertDoesNotThrow(() -> userRepository.save(user(name, email, AGE)));

        assertNotNull(saved.getUserId());
    }

    @Test
    void findById_whenUserNotExists_returnEmpty() {
        assertTrue(userRepository.findById(-1L).isEmpty());
    }

    @Test
    void findByEmail_whenUserExists_shouldReturnUser() {
        User saved = userRepository.save(user("Ivan", EMAIL, AGE));

        Optional<User> found = userRepository.findByEmail(EMAIL);

        assertTrue(found.isPresent());
        assertEquals(saved.getUserId(), found.get().getUserId());
    }

    @Test
    void findByEmail_whenUserNotExists_returnEmpty() {
        userRepository.save(user("Ivan", EMAIL, AGE));

        assertTrue(userRepository.findByEmail("other@example.com").isEmpty());
    }

    @Test
    void existsByEmail_shouldBeTrueOnlyForStoredEmail() {
        assertFalse(userRepository.existsByEmail(EMAIL));

        userRepository.save(user("Ivan", EMAIL, AGE));

        assertTrue(userRepository.existsByEmail(EMAIL));
        assertFalse(userRepository.existsByEmail("other@example.com"));
    }

    @Test
    void deleteById_shouldRemoveUser() {
        User saved = userRepository.save(user("Ivan", EMAIL, AGE));

        userRepository.deleteById(saved.getUserId());

        assertTrue(userRepository.findById(saved.getUserId()).isEmpty());
        assertEquals(0, userRepository.count());
    }
}
