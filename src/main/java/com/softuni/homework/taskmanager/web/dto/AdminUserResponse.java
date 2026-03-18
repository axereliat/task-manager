package com.softuni.homework.taskmanager.web.dto;

import com.softuni.homework.taskmanager.model.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdminUserResponse {

    private Long id;
    private String username;
    private String email;
    private User.Role role;
    private long taskCount;
    private LocalDateTime createdAt;
}
