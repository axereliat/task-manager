package com.softuni.homework.taskmanager.web.dto;

import com.softuni.homework.taskmanager.model.Task;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private Task.Priority priority;
    private Task.Status status;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String categoryName;
    private long commentCount;
    private String ownerUsername;
}
