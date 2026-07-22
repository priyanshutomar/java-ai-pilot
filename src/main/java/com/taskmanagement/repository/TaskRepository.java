package com.taskmanagement.repository;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Auto-generated method - do not modify manually.
     * Retrieves a paginated list of tasks filtered by their status.
     *
     * @param status   the task status to filter by
     * @param pageable pagination and sorting parameters
     * @return a page of tasks matching the given status
     */
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
}
