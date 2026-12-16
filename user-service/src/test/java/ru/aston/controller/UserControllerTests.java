package ru.aston.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hateoas.autoconfigure.HypermediaAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ru.aston.exception.ErrorHandler;
import ru.aston.exception.EmailConflictException;
import ru.aston.exception.UserNotFoundException;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;
import ru.aston.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({ErrorHandler.class, UserModelAssembler.class})
@ImportAutoConfiguration(HypermediaAutoConfiguration.class)
public class UserControllerTests {

    private static final String BASE = "/v1/users";
    private static final String BASE_URL = "http://localhost" + BASE;
    private static final String EMAIL = "email@example.com";
    private static final long ID = 1L;
    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private static UserDto dto(String name, String email) {
        return UserDto.builder()
                .name(name)
                .email(email)
                .age((short) 30)
                .build();
    }

    private static UserDtoFull fullDto(Long id, String name, String email) {
        return UserDtoFull.builder()
                .userId(id)
                .name(name)
                .email(email)
                .age((short) 30)
                .createdAt(CREATED_AT)
                .build();
    }

    private static MockHttpServletRequestBuilder withUser(MockHttpServletRequestBuilder request,
                                                          String name, String email, String age) {
        UserDto userDto = new UserDto(
                name,
                email,
                age != null ? Short.parseShort(age) : null
        );

        ObjectMapper objectMapper = new ObjectMapper();

        return request
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto));
    }

    private static ResultMatcher hasUserLinks(long id) {
        String self = BASE_URL + "/" + id;
        return result -> {
            jsonPath("$._links.self.href").value(self).match(result);
            jsonPath("$._links.update.href").value(self).match(result);
            jsonPath("$._links.delete.href").value(self + "/remove").match(result);
        };
    }

    private static ResultMatcher hasFullUserLinks(long id, String email) {
        return result -> {
            hasUserLinks(id).match(result);
            jsonPath("$._links.byEmail.href")
                    .value(BASE_URL + "/email/" + email.replace("@", "%40"))
                    .match(result);
        };
    }

    static Stream<Arguments> invalidUsers() {
        return Stream.of(
                arguments(null, EMAIL, "30"),
                arguments("", EMAIL, "30"),
                arguments("x".repeat(61), EMAIL, "30"),
                arguments("Ivan", null, "30"),
                arguments("Ivan", "not-an-email", "30"),
                arguments("Ivan", "a".repeat(52) + "@test.com", "30"),
                arguments("Ivan", EMAIL, null));
    }

    @Test
    void createUser_whenDataIsValid_returnCreated() throws Exception {
        UserDto input = dto("Ivan", EMAIL);
        when(userService.createUser(input)).thenReturn(fullDto(ID, "Ivan", EMAIL));

        mockMvc.perform(withUser(post(BASE), "Ivan", EMAIL, "30"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(ID))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                .andExpect(hasFullUserLinks(ID, EMAIL));

        verify(userService).createUser(input);
    }

    @ParameterizedTest(name = "createUser: {0}")
    @MethodSource("invalidUsers")
    void createUser_whenDataIsInvalid_returnBadRequest(String name, String email, String age)
            throws Exception {
        mockMvc.perform(withUser(post(BASE), name, email, age))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_whenEmailExists_returnConflict() throws Exception {
        UserDto input = dto("Ivan", EMAIL);
        when(userService.createUser(input)).thenThrow(new EmailConflictException("Email already exists"));

        mockMvc.perform(withUser(post(BASE), "Ivan", EMAIL, "30"))
                .andExpect(status().isConflict());
    }

    @Test
    void updateUser_whenDataIsValid_returnOk() throws Exception {
        UserDto input = dto("Petr", "new@example.com");
        when(userService.updateUser(input, ID)).thenReturn(input);

        mockMvc.perform(withUser(put(BASE + "/{id}", ID), "Petr", "new@example.com", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Petr"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(hasUserLinks(ID))
                .andExpect(jsonPath("$._links.byEmail").doesNotExist());

        verify(userService).updateUser(input, ID);
    }

    @ParameterizedTest(name = "updateUser: {0}")
    @MethodSource("invalidUsers")
    void updateUser_whenDataIsInvalid_returnBadRequest(String name, String email, String age)
            throws Exception {
        mockMvc.perform(withUser(put(BASE + "/{id}", ID), name, email, age))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @ParameterizedTest(name = "updateUser: id = {0}")
    @ValueSource(longs = {0, -1})
    void updateUser_whenIdIsNotPositive_returnBadRequest(long id) throws Exception {
        mockMvc.perform(withUser(put(BASE + "/{id}", id), "Ivan", EMAIL, "30"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void updateUser_whenUserNotExists_returnNotFound() throws Exception {
        UserDto input = dto("Ivan", EMAIL);
        when(userService.updateUser(input, ID)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(withUser(put(BASE + "/{id}", ID), "Ivan", EMAIL, "30"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_whenEmailExists_returnConflict() throws Exception {
        UserDto input = dto("Ivan", EMAIL);
        when(userService.updateUser(input, ID)).thenThrow(new EmailConflictException("Email already exists"));

        mockMvc.perform(withUser(put(BASE + "/{id}", ID), "Ivan", EMAIL, "30"))
                .andExpect(status().isConflict());
    }

    @Test
    void getUserById_whenUserExists_returnOk() throws Exception {
        when(userService.findUserById(ID)).thenReturn(fullDto(ID, "Ivan", EMAIL));

        mockMvc.perform(get(BASE + "/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(ID))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                .andExpect(hasFullUserLinks(ID, EMAIL));
    }

    @ParameterizedTest(name = "getUserById: id = {0}")
    @ValueSource(longs = {0, -1})
    void getUserById_whenIdIsNotPositive_returnBadRequest(long id) throws Exception {
        mockMvc.perform(get(BASE + "/{id}", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void getUserById_whenUserNotExists_returnNotFound() throws Exception {
        when(userService.findUserById(ID)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get(BASE + "/{id}", ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUserByEmail_whenUserExists_returnOk() throws Exception {
        when(userService.findUserByEmail(EMAIL)).thenReturn(fullDto(ID, "Ivan", EMAIL));

        mockMvc.perform(get(BASE + "/email/{email}", EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(ID))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(hasFullUserLinks(ID, EMAIL));
    }

    @Test
    void getUserByEmail_whenEmailIsNotValid_returnBadRequest() throws Exception {
        mockMvc.perform(get(BASE + "/email/{email}", "not-an-email"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void getUserByEmail_whenUserNotExists_returnNotFound() throws Exception {
        when(userService.findUserByEmail(EMAIL)).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get(BASE + "/email/{email}", EMAIL))
                .andExpect(status().isNotFound());
    }

    @Test
    void removeUser_whenIdIsValid_returnOk() throws Exception {
        mockMvc.perform(delete(BASE + "/{id}/remove", ID))
                .andExpect(status().isOk());

        verify(userService).deleteUserById(ID);
    }

    @ParameterizedTest(name = "removeUser: id = {0}")
    @ValueSource(longs = {0, -9})
    void removeUser_whenIdIsNotPositive_returnBadRequest(long id) throws Exception {
        mockMvc.perform(delete(BASE + "/{id}/remove", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }
}