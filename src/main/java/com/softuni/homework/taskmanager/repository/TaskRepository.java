package com.softuni.homework.taskmanager.repository;

import com.softuni.homework.taskmanager.model.Task;
import com.softuni.homework.taskmanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    List<Task> findByUser(User user, Sort sort);

    Page<Task> findByUser(User user, Pageable pageable);

    long countByUserAndStatus(User user, Task.Status status);

    long countByUserAndPriority(User user, Task.Priority priority);

    long countByUserAndDueDateBeforeAndStatusNot(User user, LocalDateTime date, Task.Status status);

    long countByCategory(com.softuni.homework.taskmanager.model.Category category);
}
