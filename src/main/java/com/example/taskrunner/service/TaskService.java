package com.example.taskrunner.service;

import com.example.taskrunner.exception.InvalidCommandException;
import com.example.taskrunner.exception.TaskNotFoundException;
import com.example.taskrunner.model.Task;
import com.example.taskrunner.model.TaskExecution;
import com.example.taskrunner.repo.TaskRepository;
import com.example.taskrunner.util.CommandRunner;
import com.example.taskrunner.util.CommandValidator;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class TaskService {

    private static final Duration COMMAND_TIMEOUT = Duration.ofSeconds(30);

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("No task found with id \"" + id + "\"."));
    }

    public List<Task> searchTasksByName(String name) {
        List<Task> matches = taskRepository.findByNameContainingIgnoreCase(name);
        if (matches.isEmpty()) {
            throw new TaskNotFoundException("No tasks found with name containing \"" + name + "\".");
        }
        return matches;
    }

    public Task saveOrUpdateTask(Task task) {
        String violation = CommandValidator.getViolation(task.getCommand());
        if (violation != null) {
            throw new InvalidCommandException(violation);
        }

        // Updating an existing task shouldn't wipe its run history.
        taskRepository.findById(task.getId())
                .ifPresent(existing -> task.setTaskExecutions(existing.getTaskExecutions()));

        return taskRepository.save(task);
    }

    public void deleteTask(String id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("No task found with id \"" + id + "\".");
        }
        taskRepository.deleteById(id);
    }

    public TaskExecution runTask(String id) {
        Task task = getTaskById(id);

        String violation = CommandValidator.getViolation(task.getCommand());
        if (violation != null) {
            throw new InvalidCommandException(violation);
        }

        TaskExecution execution = executeCommand(task.getCommand());
        task.getTaskExecutions().add(execution);
        taskRepository.save(task);
        return execution;
    }

    private TaskExecution executeCommand(String command) {
        Instant startTime = Instant.now();
        String output = CommandRunner.run(command, COMMAND_TIMEOUT);
        return new TaskExecution(startTime, Instant.now(), output);
    }
}
