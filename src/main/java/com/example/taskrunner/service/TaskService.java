package com.example.taskrunner.service;

import com.example.taskrunner.exception.InvalidCommandException;
import com.example.taskrunner.exception.TaskNotFoundException;
import com.example.taskrunner.model.Task;
import com.example.taskrunner.model.TaskExecution;
import com.example.taskrunner.repo.TaskRepository;
import com.example.taskrunner.util.CommandValidator;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class TaskService {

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
        StringBuilder output = new StringBuilder();
        int exitCode;

        try {
            boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
            ProcessBuilder builder = isWindows
                    ? new ProcessBuilder("cmd.exe", "/c", command)
                    : new ProcessBuilder("sh", "-c", command);
            builder.redirectErrorStream(true);

            Process process = builder.start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append(System.lineSeparator());
                }
            }
            exitCode = process.waitFor();
        } catch (IOException e) {
            exitCode = -1;
            output.append("Failed to start command: ").append(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            exitCode = -1;
            output.append("Command execution was interrupted.");
        }

        Instant endTime = Instant.now();
        String formattedOutput = "ExitCode: " + exitCode + System.lineSeparator() + output;
        return new TaskExecution(startTime, endTime, formattedOutput);
    }
}
