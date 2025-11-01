package ru.lexeq.SpringBootProject.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.lexeq.SpringBootProject.dto.TaskDto;
import ru.lexeq.SpringBootProject.dto.UserDto;
import ru.lexeq.SpringBootProject.entity.User;
import ru.lexeq.SpringBootProject.service.UserService;
import ru.lexeq.SpringBootProject.service.TaskService;

import java.util.ArrayList;
import java.util.List;

@Controller
public class SecurityController {

    private UserService userService;
    private TaskService taskService;

    // Добавляем @Autowired к конструктору
    @Autowired
    public SecurityController(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    /*
    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/dashboard";
    }
     */

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        UserDto user = new UserDto();
        model.addAttribute("user", user);
        return "register";
    }

    @PostMapping("/register/save")
    public String registration(
            @Valid
            @ModelAttribute("user")
            UserDto userDto,
            BindingResult result,
            Model model
    ) {
        User existingUser = userService.findUserByEmail(userDto.getEmail());

        if (existingUser != null &&
                existingUser.getEmail() != null &&
                !existingUser.getEmail().isEmpty()
        ) {
            result.rejectValue("email", null,
                    "На этот адрес эл почты уже зарегистрирована учетная запись");
        }

        if (result.hasErrors()) {
            model.addAttribute("user", userDto);
            return "register";
        }

        userService.saveUser(userDto);
        return "redirect:/register?success";
    }

    @GetMapping("/users")
    public String users(Model model) {
        List<UserDto> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "users";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/user/{id}/tasks")
    public String userTasks(@PathVariable Integer id, Model model) {
        UserDto user = userService.findUserById(id);
        List<TaskDto> tasks = taskService.findTasksByUserId(id);

        model.addAttribute("user", user);
        model.addAttribute("tasks", tasks);
        return "user-tasks";
    }

    @GetMapping("/user/{id}/edit-roles")
    public String showEditRolesForm(@PathVariable Integer id, Model model) {
        UserDto user = userService.findUserById(id);
        List<String> allRoles = userService.getAllRoleNames();

        model.addAttribute("user", user);
        model.addAttribute("allRoles", allRoles);
        model.addAttribute("currentRoles", user.getRoles());

        return "edit-user-roles";
    }

    @PostMapping("/user/{id}/update-roles")
    public String updateUserRoles(@PathVariable Integer id,
                                  @RequestParam(value = "roles", required = false) List<String> selectedRoles,
                                  Model model) {
        try {
            // Если не выбрано ни одной роли, устанавливаем пустой список
            if (selectedRoles == null) {
                selectedRoles = new ArrayList<>();
            }

            userService.updateUserRoles(id, selectedRoles);
            return "redirect:/users?success=roles_updated";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при обновлении ролей: " + e.getMessage());
            return "redirect:/users?error=update_failed";
        }
    }
}
