package ru.aston.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.inner.UserCreateEvent;
import ru.aston.dto.inner.UserDeleteEvent;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.exception.EmailConflictException;
import ru.aston.exception.UserNotFoundException;
import ru.aston.model.User;
import ru.aston.model.mapper.UserMapper;
import ru.aston.storage.UserRepository;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repository;
    private final UserMapper mapper;
    private final ApplicationEventPublisher publisher;

    @Override
    @Transactional
    public UserDtoFull createUser(UserDto userDto) {
        checkEmail(userDto.getEmail());
        User user = mapper.toUser(userDto);
        UserDtoFull dto = mapper.toFullDto(repository.save(user));
        publisher.publishEvent(new UserCreateEvent(dto));
        return dto;
    }

    @Override
    @Transactional
    public UserDto updateUser(UserDto userDto, Long id) {
        User user = repository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (!user.getEmail().equals(userDto.getEmail())) {
            checkEmail(userDto.getEmail());
        }
        User updatedUser = mapper.toUser(userDto);
        updatedUser.setUserId(user.getUserId());
        updatedUser.setCreatedAt(user.getCreatedAt());

        return mapper.toDto(repository.save(updatedUser));
    }

    @Override
    public UserDtoFull findUserById(Long id) {
        return mapper.toFullDto(repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found")));
    }

    @Override
    public UserDtoFull findUserByEmail(String email) {
        return mapper.toFullDto(repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found")));
    }

    @Override
    @Transactional
    public void deleteUserById(Long id) {
        repository.findById(id).ifPresent((user) -> {
            repository.delete(user);
            publisher.publishEvent(new UserDeleteEvent(Instant.now(), mapper.toFullDto(user)));
        });
    }

    private void checkEmail(String email) {
        if (repository.existsByEmail(email)) {
            throw new EmailConflictException("Email already exists");
        }
    }
}
