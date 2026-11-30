package com.company.tasktracker.service;

import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;
import com.company.tasktracker.entity.Task;
import com.company.tasktracker.entity.TaskPriority;
import com.company.tasktracker.entity.TaskStatus;
import com.company.tasktracker.exception.TaskNotFoundException;
import com.company.tasktracker.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskShouldDefaultStatusToTodoAndPriorityToMedium() {
        CreateTaskRequest request = new CreateTaskRequest("  Build REST API  ", "  Spring Boot CRUD  ", null, null);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task saved = invocation.getArgument(0);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        TaskResponse response = taskService.createTask(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Build REST API");
        assertThat(response.description()).isEqualTo("Spring Boot CRUD");
        assertThat(response.status()).isEqualTo(TaskStatus.TODO);
        assertThat(response.priority()).isEqualTo(TaskPriority.MEDIUM);
    }

    @Test
    void getTasksShouldNormalizeBlankQueryToNull() {
        Pageable pageable = PageRequest.of(0, 10);
        Task task = sampleTask(10L, "Write unit tests", TaskStatus.TODO, TaskPriority.HIGH);
        when(taskRepository.searchTasks(TaskStatus.TODO, TaskPriority.HIGH, null, pageable))
                .thenReturn(new PageImpl<>(List.of(task)));

        Page<TaskResponse> page = taskService.getTasks(TaskStatus.TODO, TaskPriority.HIGH, "   ", pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).title()).isEqualTo("Write unit tests");
    }

    @Test
    void getTaskByIdShouldThrowWhenMissing() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateTaskShouldUpdateAllEditableFields() {
        Task existing = sampleTask(5L, "Old title", TaskStatus.TODO, TaskPriority.LOW);
        when(taskRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateTaskRequest request = new UpdateTaskRequest(
                "Updated title",
                "Updated description",
                TaskStatus.COMPLETED,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 31)
        );

        TaskResponse response = taskService.updateTask(5L, request);

        assertThat(response.title()).isEqualTo("Updated title");
        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(response.priority()).isEqualTo(TaskPriority.HIGH);
        assertThat(response.dueDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    @Test
    void updateTaskStatusShouldChangeOnlyStatus() {
        Task existing = sampleTask(7L, "Add Postman suite", TaskStatus.TODO, TaskPriority.MEDIUM);
        when(taskRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.updateTaskStatus(7L, TaskStatus.IN_PROGRESS);

        assertThat(response.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(response.title()).isEqualTo("Add Postman suite");
    }

    @Test
    void deleteTaskShouldDeleteWhenExists() {
        when(taskRepository.existsById(3L)).thenReturn(true);

        taskService.deleteTask(3L);

        verify(taskRepository).deleteById(3L);
    }

    @Test
    void deleteTaskShouldThrowWhenMissing() {
        when(taskRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(404L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    private Task sampleTask(Long id, String title, TaskStatus status, TaskPriority priority) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription("Sample description");
        task.setStatus(status);
        task.setPriority(priority);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        return task;
    }
}
