package ru.aston.controller;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Component;
import ru.aston.dto.common.UserDto;
import ru.aston.dto.common.UserDtoFull;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class UserModelAssembler {

    public EntityModel<UserDtoFull> toModel(UserDtoFull user) {
        EntityModel<UserDtoFull> model = EntityModel.of(user, userLinks(user.getUserId()));
        model.add(linkTo(methodOn(UserController.class).getUserByEmail(user.getEmail())).withRel("byEmail"));
        return model;
    }

    public EntityModel<UserDto> toModel(UserDto user, Long id) {
        return EntityModel.of(user, userLinks(id));
    }

    private List<Link> userLinks(Long id) {
        return List.of(
                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).updateUser(null, id)).withRel("update"),
                // removeUser возвращает void, поэтому methodOn тут не подходит
                linkTo(methodOn(UserController.class).getUserById(id)).slash("remove").withRel("delete"));
    }
}