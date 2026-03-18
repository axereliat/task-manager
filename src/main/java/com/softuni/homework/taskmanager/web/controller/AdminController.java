package com.softuni.homework.taskmanager.web.controller;

import com.softuni.homework.taskmanager.model.User;
import com.softuni.homework.taskmanager.repository.TaskRepository;
import com.softuni.homework.taskmanager.repository.UserRepository;
import com.softuni.homework.taskmanager.service.TaskService;
import com.softuni.homework.taskmanager.web.dto.AdminUserResponse;
import com.softuni.homework.taskmanager.web.dto.PagedResponse;
import com.softuni.homework.taskmanager.web.dto.TaskResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskService taskService;

    @GetMapping("/tasks")
    public ResponseEntity<PagedResponse<TaskResponse>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<com.softuni.homework.taskmanager.model.Task> taskPage = taskRepository.findAll(pageable);
        PagedResponse<TaskResponse> response = PagedResponse.<TaskResponse>builder()
                .content(taskPage.getContent().stream().map(taskService::toResponse).collect(Collectors.toList()))
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<AdminUserResponse> response = users.stream()
                .map(u -> AdminUserResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .taskCount(u.getTasks() != null ? u.getTasks().size() : 0)
                        .createdAt(u.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
