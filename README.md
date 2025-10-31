# 🧩 Task 1 — Taskrunner REST API (Java + Spring Boot + MongoDB)

**Candidate:** Kavin Kishore A  
**Date:** 31/10/2025, 9:10 PM  

---

## 📘 Overview

A simple **Spring Boot REST API** that manages **Task** objects stored in **MongoDB**.  
Each task can be created, searched, deleted, and executed, with each execution stored as a record.

---

## ⚙️ How to Run

1. **Start MongoDB**
   - Option 1 (Docker):
     ```bash
     docker run -p 27017:27017 -d mongo:6
     ```
   - Option 2 (Windows):
     Make sure the **MongoDB service** is running locally.

2. **Run Application**
   - Open the project in **IntelliJ IDEA** (as a Maven project).
   - Run the main class:
     ```
     com.example.taskrunner.TaskrunnerApplication
     ```

3. **Base API URL**
   - http://localhost:8080/api/tasks


📝 **Note:**  
All API tests were executed using **Windows PowerShell**, producing identical results to `curl`.

---

## 📡 API Examples

**Create or Update Task**
```bash
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks" -Method PUT `
-Headers @{ "Content-Type" = "application/json" } `
-Body '{"id":"123","name":"Print Hello","owner":"Kavin Kishore","command":"echo Hello World!"}'

Get All Tasks
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks"

Search Tasks
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/search?q=Hello"

Run Task
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/123/run" -Method PUT

Delete Task
Invoke-RestMethod -Uri "http://localhost:8080/api/tasks/123" -Method DELETE

---

🧠 MongoDB

MongoDB stores two collections:

tasks → stores task details (id, name, owner, command)
taskExecutions → stores execution logs and results

Default connection URI (in application.properties):
spring.data.mongodb.uri=mongodb://localhost:27017/tasksdb

---

📸 Screenshots

All screenshots are stored in the /screenshots folder.
| # | Description                                   | File                          |
| - | --------------------------------------------- | ----------------------------- |
| 1 | PowerShell PUT request creating task          | `1_powershell_put_task.png`   |
| 2 | MongoDB Compass showing `tasksdb`             | `2_compass_taskdb.png`        |
| 3 | PUT TaskExecution command                     | `3_put_taskexecution.png`     |
| 4 | MongoDB Compass showing task execution record | `4_compass_taskexecution.png` |
| 5 | GET all tasks output                          | `5_get_all_tasks.png`         |

---

📂 Repository Structure
taskrunner/
 ├── src/
 │   ├── main/java/com/example/taskrunner/
 │   │   ├── controller/TaskController.java
 │   │   ├── model/Task.java
 │   │   ├── model/TaskExecution.java
 │   │   ├── repo/TaskRepository.java
 │   │   ├── service/TaskService.java
 │   │   ├── util/CommandValidator.java
 │   │   └── TaskrunnerApplication.java
 │   └── resources/
 │       ├── application.properties
 │       └── application.yml
 ├── screenshots/
 ├── pom.xml
 ├── README.md
 ├── mvnw
 ├── mvnw.cmd
 └── .gitignore
