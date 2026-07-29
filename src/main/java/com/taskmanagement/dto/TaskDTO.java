package com.taskmanagement.dto;

import com.taskmanagement.entity.TaskStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private Long dueDateTimestamp;
    private String dueBy;
    private TaskStatus status;
    private LocalDateTime createdAt;
}
