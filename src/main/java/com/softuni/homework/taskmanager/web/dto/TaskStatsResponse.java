package com.softuni.homework.taskmanager.web.dto;

import com.softuni.homework.taskmanager.model.Task;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class TaskStatsResponse {

    private long total;
    private Map<Task.Status, Long> byStatus;
    private Map<Task.Priority, Long> byPriority;
    private long overdue;
}
