package ru.aston.IntegrationTests;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.aston.exception.EmailConflictException;
import ru.aston.exception.UserNotFoundException;
import ru.aston.kafka.EventProducer;
import ru.aston.model.User;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.service.UserService;
import ru.aston.storage.UserRepository;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;


public class UserServiceIntegrationTests extends PostgreSQL {

    private static final String EMAIL = "email@example.com";
    private static final String NEW_EMAIL = "new@example.com";

    @MockitoBean
    private EventProducer eventProducer;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private static UserDto dto(String name, String email) {
        return UserDto.builder()
                .name(name)
                .email(email)
                .age((short) 30)
                .build();
    }

    @BeforeEach
    void cleanUsers() {
        userRepository.deleteAll();
    }

    @Test
    void createUser_whenEmailIsFree_shouldPersistUserAndReturnFullDto() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        assertNotNull(created.getUserId());
        assertNotNull(created.getCreatedAt());
        assertEquals("Ivan", created.getName());
        assertEquals(EMAIL, created.getEmail());
        User fromDb = userRepository.findById(created.getUserId()).orElseThrow();
        assertEquals(EMAIL, fromDb.getEmail());
        assertNotNull(fromDb.getCreatedAt());
        assertEquals(1, userRepository.count());
    }

    @Test
    void createUser_whenEmailExists_throwException() {
        userService.createUser(dto("Ivan", EMAIL));

        EmailConflictException ex = assertThrows(EmailConflictException.class,
                () -> userService.createUser(dto("Petr", EMAIL)));

        assertEquals("Email already exists", ex.getMessage());
        assertEquals(1, userRepository.count());
    }

    @Test
    void createUser_whenDataIsInvalid_shouldNotSaveUser() {
        UserDto invalid = dto("Ivan", "not-an-email");

        Exception thrown = assertThrows(Exception.class, () -> userService.createUser(invalid));

        assertInstanceOf(ConstraintViolationException.class, NestedExceptionUtils.getMostSpecificCause(thrown));
        assertEquals(0, userRepository.count());
    }

    @Test
    void updateUser_whenEmailChangedAndFree_shouldUpdateUser() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        UserDto updated = userService.updateUser(dto("Petr", NEW_EMAIL), created.getUserId());

        assertEquals("Petr", updated.getName());
        assertEquals(NEW_EMAIL, updated.getEmail());
        User fromDb = userRepository.findById(created.getUserId()).orElseThrow();
        assertEquals("Petr", fromDb.getName());
        assertEquals(NEW_EMAIL, fromDb.getEmail());
        assertEquals(1, userRepository.count());
    }

    @Test
    void updateUser_whenEmailNotChanged_shouldUpdateOtherFields() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        userService.updateUser(dto("Petr", EMAIL), created.getUserId());

        User fromDb = userRepository.findById(created.getUserId()).orElseThrow();
        assertEquals("Petr", fromDb.getName());
        assertEquals(EMAIL, fromDb.getEmail());
    }

    @Test
    void updateUser_whenEmailBelongsToAnotherUser_throwException() {
        UserDtoFull first = userService.createUser(dto("Ivan", EMAIL));
        userService.createUser(dto("Petr", NEW_EMAIL));

        EmailConflictException ex = assertThrows(EmailConflictException.class,
                () -> userService.updateUser(dto("Ivan", NEW_EMAIL), first.getUserId()));

        assertEquals("Email already exists", ex.getMessage());
        assertEquals(EMAIL, userRepository.findById(first.getUserId()).orElseThrow().getEmail());
    }

    @Test
    void updateUser_whenUserNotExists_throwException() {
        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(dto("Ivan", EMAIL), -1L));

        assertEquals("User not found", ex.getMessage());
        assertEquals(0, userRepository.count());
    }

    @Test
    void updateUser_shouldKeepCreatedAt() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));
        Instant createdAtBefore = userService.findUserById(created.getUserId()).getCreatedAt();

        userService.updateUser(dto("Petr", EMAIL), created.getUserId());

        Instant createdAtAfter = userService.findUserById(created.getUserId()).getCreatedAt();
        assertEquals(createdAtBefore, createdAtAfter);
    }

    @Test
    void findUserById_whenUserExists_shouldReturnFullDto() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        UserDtoFull found = userService.findUserById(created.getUserId());

        assertEquals(created.getUserId(), found.getUserId());
        assertEquals("Ivan", found.getName());
        assertEquals(EMAIL, found.getEmail());
        assertEquals((short) 30, found.getAge());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void findUserById_whenUserNotExists_throwException() {
        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.findUserById(-1L));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void findUserByEmail_whenUserExists_shouldReturnFullDto() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        UserDtoFull found = userService.findUserByEmail(EMAIL);

        assertEquals(created.getUserId(), found.getUserId());
        assertEquals("Ivan", found.getName());
    }

    @Test
    void findUserByEmail_whenUserNotExists_throwException() {
        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> userService.findUserByEmail(EMAIL));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void deleteUserById_shouldRemoveUser() {
        UserDtoFull created = userService.createUser(dto("Ivan", EMAIL));

        userService.deleteUserById(created.getUserId());

        assertTrue(userRepository.findById(created.getUserId()).isEmpty());
        assertThrows(UserNotFoundException.class, () -> userService.findUserById(created.getUserId()));
    }
}
