package com.softuni.homework.taskmanager.service;

import com.softuni.homework.taskmanager.model.Category;
import com.softuni.homework.taskmanager.model.Task;
import com.softuni.homework.taskmanager.model.User;
import com.softuni.homework.taskmanager.repository.CategoryRepository;
import com.softuni.homework.taskmanager.repository.CommentRepository;
import com.softuni.homework.taskmanager.repository.TaskRepository;
import com.softuni.homework.taskmanager.web.dto.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public PagedResponse<TaskResponse> getTasks(TaskFilterParams filter, Pageable pageable) {
        User user = userService.getCurrentUser();
        Specification<Task> spec = buildSpec(filter, user);
        Page<Task> page = taskRepository.findAll(spec, pageable);
        return PagedResponse.<TaskResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long id) {
        Task task = findTaskForCurrentUser(id);
        return toResponse(task);
    }

    public TaskResponse createTask(TaskRequest req) {
        User user = userService.getCurrentUser();
        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setPriority(req.getPriority() != null ? req.getPriority() : Task.Priority.MEDIUM);
        task.setStatus(req.getStatus() != null ? req.getStatus() : Task.Status.TODO);
        task.setDueDate(req.getDueDate());
        task.setUser(user);
        if (req.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndUser(req.getCategoryId(), user)
                    .orElseThrow(() -> new EntityNotFoundException("Category not found: " + req.getCategoryId()));
            task.setCategory(category);
        }
        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateTask(Long id, TaskRequest req) {
        Task task = findTaskForCurrentUser(id);
        User user = task.getUser();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getStatus() != null) task.setStatus(req.getStatus());
        task.setDueDate(req.getDueDate());
        if (req.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndUser(req.getCategoryId(), user)
                    .orElseThrow(() -> new EntityNotFoundException("Category not found: " + req.getCategoryId()));
            task.setCategory(category);
        } else {
            task.setCategory(null);
        }
        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        Task task = findTaskForCurrentUser(id);
        taskRepository.delete(task);
    }

    public TaskResponse updateStatus(Long id, Task.Status status) {
        Task task = findTaskForCurrentUser(id);
        task.setStatus(status);
        return toResponse(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskStatsResponse getStats() {
        User user = userService.getCurrentUser();
        long total = taskRepository.countByUserAndStatus(user, Task.Status.TODO)
                + taskRepository.countByUserAndStatus(user, Task.Status.IN_PROGRESS)
                + taskRepository.countByUserAndStatus(user, Task.Status.IN_REVIEW)
                + taskRepository.countByUserAndStatus(user, Task.Status.DONE)
                + taskRepository.countByUserAndStatus(user, Task.Status.CANCELLED);

        Map<Task.Status, Long> byStatus = Arrays.stream(Task.Status.values())
                .collect(Collectors.toMap(s -> s, s -> taskRepository.countByUserAndStatus(user, s)));

        Map<Task.Priority, Long> byPriority = Arrays.stream(Task.Priority.values())
                .collect(Collectors.toMap(p -> p, p -> taskRepository.countByUserAndPriority(user, p)));

        long overdue = taskRepository.countByUserAndDueDateBeforeAndStatusNot(
                user, LocalDateTime.now(), Task.Status.DONE);

        return TaskStatsResponse.builder()
                .total(total)
                .byStatus(byStatus)
                .byPriority(byPriority)
                .overdue(overdue)
                .build();
    }

    // ---- helpers ----

    private Task findTaskForCurrentUser(Long id) {
        User user = userService.getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + id));
        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this task");
        }
        return task;
    }

    public TaskResponse toResponse(Task task) {
        long commentCount = commentRepository.countByTask(task);
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .categoryName(task.getCategory() != null ? task.getCategory().getName() : null)
                .commentCount(commentCount)
                .ownerUsername(task.getUser().getUsername())
                .build();
    }

    private Specification<Task> buildSpec(TaskFilterParams f, User user) {
        List<Specification<Task>> specs = new ArrayList<>();
        specs.add(hasUser(user));
        if (f.getStatus()     != null) specs.add(hasStatus(f.getStatus()));
        if (f.getPriority()   != null) specs.add(hasPriority(f.getPriority()));
        if (f.getCategoryId() != null) specs.add(hasCategory(f.getCategoryId()));
        if (f.getSearch()     != null) specs.add(titleContains(f.getSearch()));
        if (f.getDueBefore()  != null) specs.add(dueBefore(f.getDueBefore()));
        if (f.getDueAfter()   != null) specs.add(dueAfter(f.getDueAfter()));
        return (root, query, cb) -> cb.and(
                specs.stream()
                        .map(s -> s.toPredicate(root, query, cb))
                        .filter(Objects::nonNull)
                        .toArray(Predicate[]::new)
        );
    }

    private Specification<Task> hasUser(User user) {
        return (root, query, cb) -> cb.equal(root.get("user"), user);
    }

    private Specification<Task> hasStatus(Task.Status status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<Task> hasPriority(Task.Priority priority) {
        return (root, query, cb) -> cb.equal(root.get("priority"), priority);
    }

    private Specification<Task> hasCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    private Specification<Task> titleContains(String search) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + search.toLowerCase() + "%");
    }

    private Specification<Task> dueBefore(LocalDateTime date) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dueDate"), date);
    }

    private Specification<Task> dueAfter(LocalDateTime date) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dueDate"), date);
    }
}
