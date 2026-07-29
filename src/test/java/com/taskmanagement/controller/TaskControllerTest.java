package com.taskmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.dto.TaskRequest;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskRepository taskRepository;

    @Test
    void getAllTasksReturnsPagedTasks() throws Exception {
        long dueDateTimestamp = Instant.parse("2024-01-05T12:30:00Z").toEpochMilli();
        Task task = task(1L, "Write tests", "Controller coverage", dueDateTimestamp, TaskStatus.TODO);
        Page<Task> page = new PageImpl<>(List.of(task), PageRequest.of(0, 10), 1);
        when(taskRepository.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Write tests"))
                .andExpect(jsonPath("$.content[0].dueDateTimestamp").value(dueDateTimestamp))
                .andExpect(jsonPath("$.content[0].dueBy").value("2024-01-05T12:30:00Z"))
                .andExpect(jsonPath("$.content[0].status").value("TODO"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(taskRepository).findAll(any(PageRequest.class));
    }

    @Test
    void getAllTasksFiltersByStatusWhenProvided() throws Exception {
        long dueDateTimestamp = Instant.parse("2024-01-06T08:00:00Z").toEpochMilli();
        Task task = task(2L, "Review PR", "In progress", dueDateTimestamp, TaskStatus.IN_PROGRESS);
        Page<Task> page = new PageImpl<>(List.of(task), PageRequest.of(0, 10), 1);
        when(taskRepository.findByStatus(eq(TaskStatus.IN_PROGRESS), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/tasks").param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].dueBy").value("2024-01-06T08:00:00Z"))
                .andExpect(jsonPath("$.content[0].status").value("IN_PROGRESS"));

        verify(taskRepository).findByStatus(eq(TaskStatus.IN_PROGRESS), any(PageRequest.class));
        verify(taskRepository, never()).findAll(any(PageRequest.class));
    }

    @Test
    void getTaskByIdReturnsTaskWhenFound() throws Exception {
        Task task = task(3L, "Ship feature", "Done", Instant.parse("2024-01-07T18:45:00Z").toEpochMilli(), TaskStatus.DONE);
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));

        mockMvc.perform(get("/tasks/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.dueBy").value("2024-01-07T18:45:00Z"))
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void getTaskByIdReturnsNotFoundWhenMissing() throws Exception {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createTaskReturnsCreatedTask() throws Exception {
        TaskRequest request = TaskRequest.builder()
                .title("Create controller tests")
                .description("Basic coverage")
                .dueDateTimestamp(Instant.parse("2024-01-08T09:15:00Z").toEpochMilli())
                .status(TaskStatus.TODO)
                .build();
        Task savedTask = task(10L, request.getTitle(), request.getDescription(), request.getDueDateTimestamp(), request.getStatus());
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Create controller tests"))
                .andExpect(jsonPath("$.dueBy").value("2024-01-08T09:15:00Z"))
                .andExpect(jsonPath("$.status").value("TODO"));

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTaskReturnsUpdatedTask() throws Exception {
        Task existingTask = task(11L, "Old title", "Old description", Instant.parse("2024-01-04T07:20:00Z").toEpochMilli(), TaskStatus.TODO);
        TaskRequest request = TaskRequest.builder()
                .title("Updated title")
                .description("Updated description")
                .dueDateTimestamp(Instant.parse("2024-01-09T11:00:00Z").toEpochMilli())
                .status(TaskStatus.DONE)
                .build();
        Task updatedTask = task(11L, request.getTitle(), request.getDescription(), request.getDueDateTimestamp(), request.getStatus());
        when(taskRepository.findById(11L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

        mockMvc.perform(put("/tasks/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.dueBy").value("2024-01-09T11:00:00Z"))
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void deleteTaskReturnsNoContentWhenFound() throws Exception {
        Task task = task(12L, "Remove task", "Delete flow", Instant.parse("2024-01-10T14:30:00Z").toEpochMilli(), TaskStatus.TODO);
        when(taskRepository.findById(12L)).thenReturn(Optional.of(task));

        mockMvc.perform(delete("/tasks/12"))
                .andExpect(status().isNoContent());

        verify(taskRepository).delete(task);
    }

    private Task task(Long id, String title, String description, Long dueDateTimestamp, TaskStatus status) {
        return Task.builder()
                .id(id)
                .title(title)
                .description(description)
                .dueDateTimestamp(dueDateTimestamp)
                .status(status)
                .createdAt(LocalDateTime.of(2024, 1, 1, 10, 15, 30))
                .build();
    }
}
