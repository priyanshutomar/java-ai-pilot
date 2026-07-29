package com.taskmanagement.controller;

import com.taskmanagement.dto.PagedResponse;
import com.taskmanagement.dto.TaskDTO;
import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.repository.TaskRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;

    /**
     * Auto-generated method - do not modify manually.
     * Retrieves a paginated list of tasks, optionally filtered by status.
     *
     * @param page   zero-based page index (default: 0)
     * @param size   number of items per page (default: 10)
     * @param status optional status filter (TODO, IN_PROGRESS, DONE)
     * @return a 200 response containing a paginated list of tasks
     */
    @GetMapping
    public ResponseEntity<PagedResponse<TaskDTO>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TaskStatus status) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Task> taskPage = (status != null)
                ? taskRepository.findByStatus(status, pageable)
                : taskRepository.findAll(pageable);

        List<TaskDTO> content = taskPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        PagedResponse<TaskDTO> response = PagedResponse.<TaskDTO>builder()
                .content(content)
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Auto-generated method - do not modify manually.
     * Retrieves a single task by its ID.
     *
     * @param id the ID of the task to retrieve
     * @return a 200 response with the task, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(task -> ResponseEntity.ok(convertToDTO(task)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Auto-generated method - do not modify manually.
     * Creates a new task. Title is required and must not exceed 255 characters.
     * Description is optional and must not exceed 5000 characters.
     * Returns 400 with field-level error messages if validation fails.
     *
     * @param request the validated task creation request
     * @return a 201 response with the created task, or 400 on validation failure
     */
    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskRequest request) {
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDateTimestamp(request.getDueDateTimestamp())
                .status(request.getStatus())
                .build();

        Task savedTask = taskRepository.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedTask));
    }

    /**
     * Auto-generated method - do not modify manually.
     * Updates an existing task by its ID. Validation rules match those of createTask.
     *
     * @param id      the ID of the task to update
     * @param request the validated task update request
     * @return a 200 response with the updated task, 400 on validation failure, or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskRepository.findById(id)
                .map(task -> {
                    task.setTitle(request.getTitle());
                    task.setDescription(request.getDescription());
                    task.setDueDateTimestamp(request.getDueDateTimestamp());
                    if (request.getStatus() != null) {
                        task.setStatus(request.getStatus());
                    }
                    Task updatedTask = taskRepository.save(task);
                    return ResponseEntity.ok(convertToDTO(updatedTask));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Auto-generated method - do not modify manually.
     * Deletes a task by its ID.
     *
     * @param id the ID of the task to delete
     * @return a 204 No Content response, or 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(task -> {
                    taskRepository.delete(task);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private TaskDTO convertToDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .dueDateTimestamp(task.getDueDateTimestamp())
                .dueBy(toDueBy(task.getDueDateTimestamp()))
                .status(task.getStatus())
                .createdAt(task.getCreatedAt())
                .build();
    }

    private String toDueBy(Long dueDateTimestamp) {
        if (dueDateTimestamp == null) {
            return null;
        }
        return Instant.ofEpochMilli(dueDateTimestamp).toString();
    }
}
