package ru.lexeq.SpringBootProject.controller;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import ru.lexeq.SpringBootProject.dto.TaskDto;
import ru.lexeq.SpringBootProject.entity.User;
import ru.lexeq.SpringBootProject.service.TaskService;
import ru.lexeq.SpringBootProject.service.UserService;

import java.util.List;

@Controller
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userService.findUserByEmail(email);
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = getCurrentUser();
        List<TaskDto> tasks;

        if (isAdmin(currentUser)) {
            tasks = taskService.findAllTasks();
        } else {
            tasks = taskService.findAllTasksForUser(currentUser);
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("isAdmin", isAdmin(currentUser));
        model.addAttribute("currentUser", currentUser);
        return "dashboard";
    }

    @GetMapping("/addTaskForm")
    public ModelAndView addTaskForm() {
        ModelAndView mav = new ModelAndView("add-task-form");
        TaskDto task = new TaskDto();
        mav.addObject("task", task);
        return mav;
    }

    @PostMapping("/saveTask")
    public String saveTask(@Valid @ModelAttribute TaskDto task, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("task", task);
            return "add-task-form";
        }

        User currentUser = getCurrentUser();
        taskService.saveTask(task, currentUser);
        return "redirect:/dashboard";
    }

    @GetMapping("/showUpdateTaskForm")
    public ModelAndView showUpdateTaskForm(@RequestParam Integer taskId) {
        ModelAndView mav = new ModelAndView("add-task-form");
        try {
            TaskDto task = taskService.findTaskById(taskId);
            User currentUser = getCurrentUser();

            // Проверка прав доступа
            if (!isAdmin(currentUser) && !task.getUserId().equals(currentUser.getId())) {
                return new ModelAndView("redirect:/dashboard?error=access_denied");
            }

            mav.addObject("task", task);
        } catch (RuntimeException e) {
            return new ModelAndView("redirect:/dashboard?error=task_not_found");
        }
        return mav;
    }

    @GetMapping("/deleteTask")
    public String deleteTask(@RequestParam Integer taskId) {
        User currentUser = getCurrentUser();
        try {
            taskService.deleteTask(taskId, currentUser);
        } catch (RuntimeException e) {
            return "redirect:/dashboard?error=access_denied";
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/toggleTaskCompletion")
    public String toggleTaskCompletion(@RequestParam Integer taskId) {
        User currentUser = getCurrentUser();
        try {
            TaskDto task = taskService.findTaskById(taskId);

            // Проверка прав доступа
            if (!isAdmin(currentUser) && !task.getUserId().equals(currentUser.getId())) {
                return "redirect:/dashboard?error=access_denied";
            }

            task.setCompleted(!task.getCompleted());
            taskService.updateTask(task, currentUser);
        } catch (RuntimeException e) {
            return "redirect:/dashboard?error=task_not_found";
        }
        return "redirect:/dashboard";
    }
}
