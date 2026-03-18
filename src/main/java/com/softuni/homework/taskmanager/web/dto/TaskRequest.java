package com.softuni.homework.taskmanager.web.dto;

import com.softuni.homework.taskmanager.model.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskRequest {

    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private Task.Priority priority;

    private Task.Status status;

    private LocalDateTime dueDate;

    private Long categoryId;
}
