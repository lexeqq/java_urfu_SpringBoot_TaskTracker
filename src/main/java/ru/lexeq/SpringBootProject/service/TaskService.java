package ru.lexeq.SpringBootProject.service;


import ru.lexeq.SpringBootProject.dto.TaskDto;
import ru.lexeq.SpringBootProject.entity.User;

import java.util.List;

public interface TaskService {
    void saveTask(TaskDto taskDto, User user);
    void updateTask(TaskDto taskDto, User currentUser);
    void deleteTask(Integer taskId, User currentUser);
    TaskDto findTaskById(Integer taskId);
    List<TaskDto> findAllTasksForUser(User user);
    List<TaskDto> findAllTasks();
    List<TaskDto> findTasksByUserId(Integer userId);
}
