package com.softuni.homework.taskmanager.service;

import com.softuni.homework.taskmanager.model.Comment;
import com.softuni.homework.taskmanager.model.Task;
import com.softuni.homework.taskmanager.model.User;
import com.softuni.homework.taskmanager.repository.CommentRepository;
import com.softuni.homework.taskmanager.repository.TaskRepository;
import com.softuni.homework.taskmanager.web.dto.CommentRequest;
import com.softuni.homework.taskmanager.web.dto.CommentResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long taskId) {
        Task task = getTaskOwnedByCurrentUser(taskId);
        return commentRepository.findByTaskOrderByCreatedAtAsc(task).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CommentResponse addComment(Long taskId, CommentRequest req) {
        Task task = getTaskOwnedByCurrentUser(taskId);
        User user = userService.getCurrentUser();
        Comment comment = new Comment();
        comment.setContent(req.getContent());
        comment.setTask(task);
        comment.setUser(user);
        return toResponse(commentRepository.save(comment));
    }

    public void deleteComment(Long taskId, Long commentId) {
        getTaskOwnedByCurrentUser(taskId);
        User user = userService.getCurrentUser();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found: " + commentId));
        boolean isAdmin = user.getRole() == com.softuni.homework.taskmanager.model.User.Role.ADMIN;
        boolean isOwner = commentRepository.existsByIdAndUser_Username(commentId, user.getUsername());
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to delete this comment");
        }
        commentRepository.delete(comment);
    }

    private Task getTaskOwnedByCurrentUser(Long taskId) {
        User user = userService.getCurrentUser();
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task not found: " + taskId));
        if (!task.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this task");
        }
        return task;
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorUsername(comment.getUser().getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
