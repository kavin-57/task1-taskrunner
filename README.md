# 🧩 Task 1 — Taskrunner REST API (Java + Spring Boot + MongoDB)

**Candidate:** Kavin Kishore A
**Date:** 31/10/2025, 9:10 PM

---

## 📘 Overview

A **Spring Boot REST API** that manages **Task** objects stored in **MongoDB**.
Each task has a shell command; tasks can be created, searched, deleted, and executed, with every execution recorded (start time, end time, output) on the task itself.

Commands are checked against a small allowlist before they're stored or run (see **Command validation** below) — this is a basic sanity check, not a sandbox.

---

## ⚙️ How to Run

1. **Start MongoDB**
   - Option 1 (Docker):
     ```bash
     docker run -p 27017:27017 -d mongo:6
     ```
   - Option 2 (Windows):
     Make sure the **MongoDB service** is running locally.

2. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```
   Or open the project in **IntelliJ IDEA** (as a Maven project) and run the main class:
   ```
   com.example.taskrunner.TaskrunnerApplication
   ```

3. **Base API URL**
   - http://localhost:8080/api/tasks

📝 **Note:**
All API tests were executed using **Windows PowerShell**, producing identical results to `curl`.

---

## 📡 API Examples

**Create or update a task**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks" -Method Put `
-ContentType "application/json" `
-Body '{"id":"123","name":"Print Hello","owner":"Kavin","command":"echo Hello World!"}'
```

**Get all tasks**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks"
```

**Get a single task**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/123"
```

**Search tasks by name**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/search?q=Hello"
```

**Run a task**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/123/run" -Method Put
```

**Delete a task**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/123" -Method Delete
```

---

## ✅ Command validation

Before a task is saved or run, `CommandValidator` checks its `command`:

- The first word must be one of `date`, `dir`, `echo`, `hostname`, `ls`, `pwd`, `sleep`, `uname`, `ver`, `whoami`.
- Characters that chain, redirect, substitute or expand (`& | ; < > ` $ ( ) { } % ^`) and line breaks are rejected.

A run is stopped after 30 seconds, and only the first 64 KB of output is kept.

The API has **no authentication** and commands run directly on the host, so the server listens on `127.0.0.1` only. This validation is not a sandbox; do not expose the service to a network.

A rejected command returns **400 Bad Request** with a JSON body explaining why, e.g.:
```json
{ "error": "Command contains a disallowed character: \"&\"." }
```

A request for a task that doesn't exist returns **404 Not Found**:
```json
{ "error": "No task found with id \"999\"." }
```

---

## 🧠 MongoDB

MongoDB stores task data in a single collection:

- **`tasks`** (in database **`taskdb`**) — each document holds the task's `id`, `name`, `owner`, `command`, and its `taskExecutions` array (one entry per run, with `startTime`, `endTime`, `output`).

Connection URI (in `src/main/resources/application.properties`):
```
spring.data.mongodb.uri=mongodb://localhost:27017/taskdb
```

---

## 📸 Screenshots

All screenshots are stored in the `/screenshots` folder.

| # | Description                                   | File                          |
| - | --------------------------------------------- | ----------------------------- |
| 1 | PowerShell PUT request creating task          | `1_powershell_put_task.png`   |
| 2 | MongoDB Compass showing `taskdb`              | `2_compass_taskdb.png`        |
| 3 | PUT task run (execution result)               | `3_put_taskexecution.png`     |
| 4 | MongoDB Compass showing the embedded execution | `4_compass_taskexecution.png` |
| 5 | Application startup / request logs            | `5_get_all_tasks.png`         |

---

## 📂 Repository Structure

```
taskrunner/
 ├── src/
 │   ├── main/java/com/example/taskrunner/
 │   │   ├── controller/TaskController.java
 │   │   ├── model/Task.java
 │   │   ├── model/TaskExecution.java
 │   │   ├── repo/TaskRepository.java
 │   │   ├── service/TaskService.java
 │   │   ├── util/CommandValidator.java
 │   │   ├── util/CommandRunner.java
 │   │   ├── exception/TaskNotFoundException.java
 │   │   ├── exception/InvalidCommandException.java
 │   │   ├── exception/GlobalExceptionHandler.java
 │   │   └── TaskrunnerApplication.java
 │   └── resources/
 │       └── application.properties
 ├── screenshots/
 ├── pom.xml
 ├── README.md
 ├── mvnw
 ├── mvnw.cmd
 └── .gitignore
```
