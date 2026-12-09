package com.example.tasks;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository tasks;
    private final CategoryRepository categories;

    public TaskController(TaskRepository tasks, CategoryRepository categories) {
        this.tasks = tasks;
        this.categories = categories;
    }

    @GetMapping
    public List<Task> all(@RequestParam(required = false) Long categoryId) {
        return (categoryId == null) ? tasks.findAll() : tasks.findByCategoryId(categoryId);
    }

    @GetMapping("/overdue")
    public List<Task> overdue() {
        return tasks.findByDueDateBeforeAndCompletedFalse(LocalDate.now());
    }

    @GetMapping("/{id}")
    public Task one(@PathVariable Long id) {
        return tasks.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody Task task) {
        task.setId(null);
        task.setCategory(resolveCategory(task.getCategory()));
        return tasks.save(task);
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody Task in) {
        Task t = one(id);
        t.setTitle(in.getTitle());
        t.setDescription(in.getDescription());
        t.setDueDate(in.getDueDate());
        t.setCompleted(in.isCompleted());
        t.setCategory(resolveCategory(in.getCategory()));
        return tasks.save(t);
    }

    @PatchMapping("/{id}/complete")
    public Task complete(@PathVariable Long id) {
        Task t = one(id);
        t.setCompleted(true);
        return tasks.save(t);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tasks.delete(one(id));
    }

    private Category resolveCategory(Category c) {
        if (c == null || c.getId() == null) return null;
        return categories.findById(c.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category does not exist"));
    }
}
