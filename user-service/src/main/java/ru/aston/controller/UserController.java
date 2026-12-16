package ru.aston.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.service.UserService;

@Tag(name = "Пользователи", description = "Создание, изменение, поиск и удаление пользователей")
@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("v1/users")
public class UserController {
    private final UserService userService;
    private final UserModelAssembler assembler;

    @Operation(summary = "Создать пользователя",
            description = "Создаёт нового пользователя. Email должен быть уникальным.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Тело запроса не прошло валидацию",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует",
                    content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntityModel<UserDtoFull> createUser(@Valid @RequestBody UserDto userDto) {
        return assembler.toModel(userService.createUser(userDto));
    }

    @Operation(summary = "Обновить пользователя",
            description = "Полностью заменяет данные пользователя. Если email меняется, он должен быть свободен.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь обновлён", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Некорректное тело запроса или id",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Новый email уже занят другим пользователем",
                    content = @Content)
    })
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EntityModel<UserDto> updateUser(@Valid @RequestBody UserDto userDto,
                                           @Parameter(description = "ID пользователя", example = "1")
                                           @PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        return assembler.toModel(userService.updateUser(userDto, id), id);
    }

    @Operation(summary = "Получить пользователя по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Id должен быть положительным",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content)
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EntityModel<UserDtoFull> getUserById(@Parameter(description = "ID пользователя", example = "1")
                                                @PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        return assembler.toModel(userService.findUserById(id));
    }

    @Operation(summary = "Получить пользователя по email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400", description = "Email пустой или некорректный",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content)
    })
    @GetMapping("/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    public EntityModel<UserDtoFull> getUserByEmail(@Parameter(description = "Email пользователя", example = "ivan@example.com")
                                                   @PathVariable("email")
                                                   @Email(message = "Email not valid")
                                                   @NotBlank(message = "Email not should be blank") String email) {
        return assembler.toModel(userService.findUserByEmail(email));
    }

    @Operation(summary = "Удалить пользователя",
            description = "Если пользователя с таким id нет, всё равно возвращается 200.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь удалён (или не существовал)"),
            @ApiResponse(responseCode = "400", description = "Id должен быть положительным",
                    content = @Content)
    })
    @DeleteMapping("/{id}/remove")
    @ResponseStatus(HttpStatus.OK)
    public void removeUser(@Parameter(description = "ID пользователя", example = "1")
                           @PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        userService.deleteUserById(id);
    }
}