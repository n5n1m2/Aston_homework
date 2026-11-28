package ru.aston.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.aston.exceptions.EmailConflictException;
import ru.aston.exceptions.UserNotFoundException;
import ru.aston.model.User;
import ru.aston.model.dto.common.UserDto;
import ru.aston.model.dto.output.UserDtoFull;
import ru.aston.model.mapper.UserMapper;
import ru.aston.storage.UserRepository;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repository;
    private final UserMapper mapper;

    @Override
    public UserDtoFull createUser(UserDto userDto) {
        checkEmail(userDto.getEmail());
        User user = mapper.toUser(userDto);
        return mapper.toFullDto(repository.save(user));
    }

    @Override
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
    public void deleteUserById(Long id) {
        repository.deleteById(id);
    }

    private void checkEmail(String email) {
        if (repository.existsByEmail(email)) {
            throw new EmailConflictException("Email already exists");
        }
    }
}
