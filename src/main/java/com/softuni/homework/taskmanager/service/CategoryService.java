package com.softuni.homework.taskmanager.service;

import com.softuni.homework.taskmanager.model.Category;
import com.softuni.homework.taskmanager.model.User;
import com.softuni.homework.taskmanager.repository.CategoryRepository;
import com.softuni.homework.taskmanager.repository.TaskRepository;
import com.softuni.homework.taskmanager.web.dto.CategoryRequest;
import com.softuni.homework.taskmanager.web.dto.CategoryResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TaskRepository taskRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        User user = userService.getCurrentUser();
        return categoryRepository.findByUser(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse createCategory(CategoryRequest req) {
        User user = userService.getCurrentUser();
        if (categoryRepository.existsByNameAndUser(req.getName(), user)) {
            throw new IllegalStateException("Category with name '" + req.getName() + "' already exists");
        }
        Category category = new Category();
        category.setName(req.getName());
        category.setColor(req.getColor());
        category.setUser(user);
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(Long id, CategoryRequest req) {
        User user = userService.getCurrentUser();
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        if (!category.getName().equals(req.getName())
                && categoryRepository.existsByNameAndUser(req.getName(), user)) {
            throw new IllegalStateException("Category with name '" + req.getName() + "' already exists");
        }
        category.setName(req.getName());
        category.setColor(req.getColor());
        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {
        User user = userService.getCurrentUser();
        Category category = categoryRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .taskCount(taskRepository.countByCategory(category))
                .build();
    }
}
