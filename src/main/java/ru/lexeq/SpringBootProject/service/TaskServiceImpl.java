package ru.lexeq.SpringBootProject.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.lexeq.SpringBootProject.dto.TaskDto;
import ru.lexeq.SpringBootProject.entity.Task;
import ru.lexeq.SpringBootProject.entity.User;
import ru.lexeq.SpringBootProject.repository.TaskRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void saveTask(TaskDto taskDto, User user) {
        Task task = new Task();
        mapDtoToEntity(taskDto, task);
        task.setUser(user);
        taskRepository.save(task);
    }

    @Override
    public void updateTask(TaskDto taskDto, User currentUser) {
        Task task = taskRepository.findById(taskDto.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Проверка прав доступа
        if (!currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN")) &&
                !task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        mapDtoToEntity(taskDto, task);
        taskRepository.save(task);
    }

    @Override
    public void deleteTask(Integer taskId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Проверка прав доступа
        if (!currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_ADMIN")) &&
                !task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        taskRepository.deleteById(taskId);
    }

    @Override
    public TaskDto findTaskById(Integer taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return mapEntityToDto(task);
    }

    @Override
    public List<TaskDto> findAllTasksForUser(User user) {
        List<Task> tasks = taskRepository.findByUserOrderByDueDateAsc(user);
        return tasks.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDto> findAllTasks() {
        List<Task> tasks = taskRepository.findAllOrderByDueDate();
        return tasks.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDto> findTasksByUserId(Integer userId) {
        List<Task> tasks = taskRepository.findByUserIdOrderByDueDateAsc(userId);
        return tasks.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    private TaskDto mapEntityToDto(Task task) {
        TaskDto taskDto = new TaskDto();
        taskDto.setId(task.getId());
        taskDto.setTitle(task.getTitle());
        taskDto.setDescription(task.getDescription());
        taskDto.setCreatedDate(task.getCreatedDate());
        taskDto.setDueDate(task.getDueDate());
        taskDto.setCompleted(task.getCompleted());
        taskDto.setUserId(task.getUser().getId());
        taskDto.setUserFullName(task.getUser().getFirstName() + " " + task.getUser().getLastName());
        return taskDto;
    }

    private void mapDtoToEntity(TaskDto taskDto, Task task) {
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setDueDate(taskDto.getDueDate());
        task.setCompleted(taskDto.getCompleted());
    }
}
