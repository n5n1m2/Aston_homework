package ru.aston.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.aston.model.dto.common.UserDto;
import ru.aston.model.dto.output.UserDtoFull;
import ru.aston.service.UserService;

@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("v1/users")
public class UserController {
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDtoFull createUser(@Valid @RequestBody UserDto userDto) {
        return userService.createUser(userDto);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDto updateUser(@Valid @RequestBody UserDto userDto,
                              @PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        return userService.updateUser(userDto, id);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserDtoFull getUserById(@PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        return userService.findUserById(id);
    }

    @GetMapping("/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    public UserDtoFull getUserByEmail(@PathVariable("email")
                                      @Email(message = "Email not valid")
                                      @NotBlank(message = "Email not should be blank") String email) {
        return userService.findUserByEmail(email);
    }

    @DeleteMapping("/{id}/remove")
    @ResponseStatus(HttpStatus.OK)
    public void removeUser(@PathVariable("id") @Positive(message = "Id must be positive") Long id) {
        userService.deleteUserById(id);
    }
}
