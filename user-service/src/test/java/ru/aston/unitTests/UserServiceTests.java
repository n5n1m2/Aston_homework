package ru.aston.unitTests;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.aston.exception.EmailConflictException;
import ru.aston.exception.UserNotFoundException;
import ru.aston.kafka.EventProducer;
import ru.aston.model.User;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.model.mapper.UserMapper;
import ru.aston.service.UserServiceImpl;
import ru.aston.storage.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {

    private static final String EMAIL = "email@example.com";
    private static final String NEW_EMAIL = "new@example.com";
    private static final long ID = 1L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private UserServiceImpl userService;

    private static User user(Long id, String email) {
        return User.builder()
                .userId(id)
                .name("Ivan")
                .email(email)
                .age((short) 30)
                .build();
    }

    private static UserDto dto(String email) {
        return UserDto.builder()
                .name("Ivan")
                .email(email)
                .age((short) 30)
                .build();
    }

    private static UserDtoFull fullDto(Long id, String email) {
        return UserDtoFull.builder()
                .userId(id)
                .name("Ivan")
                .email(email)
                .age((short) 30)
                .build();
    }

    @Nested
    class CreateUser {

        @Test
        void createUser_whenEmailIsFree_shouldSaveAndReturnFullDto() {
            UserDto input = dto(EMAIL);
            User mapped = user(null, EMAIL);
            User saved = user(ID, EMAIL);
            UserDtoFull expected = fullDto(ID, EMAIL);
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(userMapper.toUser(input)).thenReturn(mapped);
            when(userRepository.save(mapped)).thenReturn(saved);
            when(userMapper.toFullDto(saved)).thenReturn(expected);

            UserDtoFull result = userService.createUser(input);

            assertSame(expected, result);
            InOrder order = inOrder(userRepository);
            order.verify(userRepository).existsByEmail(EMAIL);
            order.verify(userRepository).save(mapped);
        }

        @Test
        void createUser_whenEmailExists_throwException() {
            UserDto input = dto(EMAIL);
            when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

            EmailConflictException ex = assertThrows(EmailConflictException.class,
                    () -> userService.createUser(input));

            assertEquals("Email already exists", ex.getMessage());
            verify(userRepository, never()).save(any());
            verifyNoInteractions(userMapper);
        }
    }

    @Nested
    class UpdateUser {

        @Test
        void updateUser_whenEmailChangedAndFree_shouldSaveWithExistingId() {
            User existing = user(ID, EMAIL);
            UserDto input = dto(NEW_EMAIL);
            User mapped = user(null, NEW_EMAIL);
            User saved = user(ID, NEW_EMAIL);
            UserDto expected = dto(NEW_EMAIL);
            when(userRepository.findById(ID)).thenReturn(Optional.of(existing));
            when(userRepository.existsByEmail(NEW_EMAIL)).thenReturn(false);
            when(userMapper.toUser(input)).thenReturn(mapped);
            when(userRepository.save(mapped)).thenReturn(saved);
            when(userMapper.toDto(saved)).thenReturn(expected);

            UserDto result = userService.updateUser(input, ID);

            assertSame(expected, result);
            assertEquals(ID, mapped.getUserId());
            verify(userRepository).existsByEmail(NEW_EMAIL);
            verify(userRepository).save(mapped);
        }

        @Test
        void updateUser_whenEmailNotChanged_shouldNotCheckEmail() {
            User existing = user(ID, EMAIL);
            UserDto input = dto(EMAIL);
            User mapped = user(null, EMAIL);
            User saved = user(ID, EMAIL);
            UserDto expected = dto(EMAIL);
            when(userRepository.findById(ID)).thenReturn(Optional.of(existing));
            when(userMapper.toUser(input)).thenReturn(mapped);
            when(userRepository.save(mapped)).thenReturn(saved);
            when(userMapper.toDto(saved)).thenReturn(expected);

            UserDto result = userService.updateUser(input, ID);

            assertSame(expected, result);
            assertEquals(ID, mapped.getUserId());
            verify(userRepository, never()).existsByEmail(any());
        }

        @Test
        void updateUser_whenNewEmailNotFree_throwException() {
            User existing = user(ID, EMAIL);
            UserDto input = dto(NEW_EMAIL);
            when(userRepository.findById(ID)).thenReturn(Optional.of(existing));
            when(userRepository.existsByEmail(NEW_EMAIL)).thenReturn(true);

            EmailConflictException ex = assertThrows(EmailConflictException.class,
                    () -> userService.updateUser(input, ID));

            assertEquals("Email already exists", ex.getMessage());
            verify(userRepository, never()).save(any());
            verifyNoInteractions(userMapper);
        }

        @Test
        void updateUser_whenUserNotExists_throwException() {
            UserDto input = dto(EMAIL);
            when(userRepository.findById(ID)).thenReturn(Optional.empty());

            UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                    () -> userService.updateUser(input, ID));

            assertEquals("User not found", ex.getMessage());
            verify(userRepository).findById(ID);
            verifyNoMoreInteractions(userRepository);
            verifyNoInteractions(userMapper);
        }
    }

    @Nested
    class FindUserById {

        @Test
        void findUserById_whenUserExists_shouldReturnFullDto() {
            User found = user(ID, EMAIL);
            UserDtoFull expected = fullDto(ID, EMAIL);
            when(userRepository.findById(ID)).thenReturn(Optional.of(found));
            when(userMapper.toFullDto(found)).thenReturn(expected);

            assertSame(expected, userService.findUserById(ID));
        }

        @Test
        void findUserById_whenUserNotExists_throwException() {
            when(userRepository.findById(ID)).thenReturn(Optional.empty());

            UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                    () -> userService.findUserById(ID));

            assertEquals("User not found", ex.getMessage());
            verifyNoInteractions(userMapper);
        }
    }

    @Nested
    class FindUserByEmail {

        @Test
        void findUserByEmail_whenUserExists_shouldReturnFullDto() {
            User found = user(ID, EMAIL);
            UserDtoFull expected = fullDto(ID, EMAIL);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(found));
            when(userMapper.toFullDto(found)).thenReturn(expected);

            assertSame(expected, userService.findUserByEmail(EMAIL));
        }

        @Test
        void findUserByEmail_whenUserNotExists_throwException() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                    () -> userService.findUserByEmail(EMAIL));

            assertEquals("User not found", ex.getMessage());
            verifyNoInteractions(userMapper);
        }
    }
}