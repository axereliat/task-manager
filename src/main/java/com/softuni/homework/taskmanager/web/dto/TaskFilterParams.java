package com.softuni.homework.taskmanager.web.dto;

import com.softuni.homework.taskmanager.model.Task;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskFilterParams {

    private Task.Status status;
    private Task.Priority priority;
    private Long categoryId;
    private String search;
    private LocalDateTime dueBefore;
    private LocalDateTime dueAfter;
}
