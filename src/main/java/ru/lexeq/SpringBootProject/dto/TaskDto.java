package ru.lexeq.SpringBootProject.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskDto {

    private Integer id;

    @NotEmpty(message = "Название задачи не может быть пустым")
    private String title;

    private String description;

    private LocalDateTime createdDate;

    @NotNull(message = "Срок выполнения обязателен")
    private LocalDate dueDate;

    private Boolean completed = false;

    private Integer userId;
    private String userFullName;

    // Конструкторы
    public TaskDto() {
    }

    public TaskDto(Integer id, String title, String description, LocalDateTime createdDate,
                   LocalDate dueDate, Boolean completed, Integer userId, String userFullName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdDate = createdDate;
        this.dueDate = dueDate;
        this.completed = completed;
        this.userId = userId;
        this.userFullName = userFullName;
    }

    // Геттеры и сеттеры
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }
}
