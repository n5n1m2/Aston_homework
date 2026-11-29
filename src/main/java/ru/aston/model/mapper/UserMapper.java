package ru.aston.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.aston.model.User;
import ru.aston.model.dto.common.UserDto;
import ru.aston.model.dto.output.UserDtoFull;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.Instant.now())")
    User toUser(UserDto userDto);
    UserDtoFull toFullDto(User user);
}
