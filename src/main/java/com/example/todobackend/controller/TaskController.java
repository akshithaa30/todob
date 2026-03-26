package com.example.todobackend.controller;

import com.example.todobackend.entity.Task;
import com.example.todobackend.entity.User;
import com.example.todobackend.repository.TaskRepository;
import com.example.todobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    TaskRepository taskRepository;

    @Autowired
    UserRepository userRepository;

    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
    }

    @GetMapping
    public List<Task> getAllTasks() {
        User user = getCurrentUser();
        return taskRepository.findByUserId(user.getId());
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {
        task.setUser(getCurrentUser());
        task.setCompleted(false);
        return taskRepository.save(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody Task taskDetails) {
        User user = getCurrentUser();
        Task task = taskRepository.findById(id).orElseThrow();

        if (!task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        task.setTitle(taskDetails.getTitle());
        task.setCompleted(taskDetails.isCompleted());
        Task updatedTask = taskRepository.save(task);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        User user = getCurrentUser();
        Task task = taskRepository.findById(id).orElseThrow();

        if (!task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        taskRepository.delete(task);
        return ResponseEntity.ok("Task deleted successfully");
    }
}
