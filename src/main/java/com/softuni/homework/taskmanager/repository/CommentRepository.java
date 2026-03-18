package com.softuni.homework.taskmanager.repository;

import com.softuni.homework.taskmanager.model.Comment;
import com.softuni.homework.taskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTaskOrderByCreatedAtAsc(Task task);

    long countByTask(Task task);

    boolean existsByIdAndUser_Username(Long id, String username);
}
