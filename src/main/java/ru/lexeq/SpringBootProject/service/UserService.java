package ru.lexeq.SpringBootProject.service;

import ru.lexeq.SpringBootProject.dto.UserDto;
import ru.lexeq.SpringBootProject.entity.User;

import java.util.List;

public interface UserService {

    void saveUser(UserDto userDto);

    User findUserByEmail(String email);

    List<UserDto> findAllUsers();

    UserDto findUserById(Integer id);

    void updateUserRoles(Integer userId, List<String> roleNames);
    List<String> getAllRoleNames();

}
