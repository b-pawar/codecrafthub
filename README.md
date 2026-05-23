# CodeCraftHub 🚀

> A lightweight, beginner-friendly REST API for tracking your developer learning journey.
> Built with **Java 17 + Spring Boot 3** — no database required. This service is generated with Claude Sonnet 4.6 (Adaptive).

---

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
  - [Course Object](#course-object)
  - [POST /api/courses](#1-post-apicourses--create-a-course)
  - [GET /api/courses](#2-get-apicourses--list-all-courses)
  - [GET /api/courses/{id}](#3-get-apicoursesid--get-one-course)
  - [PUT /api/courses/{id}](#4-put-apicoursesid--update-a-course)
  - [DELETE /api/courses/{id}](#5-delete-apicoursesid--delete-a-course)
- [HTTP Status Code Reference](#http-status-code-reference)
- [Error Response Format](#error-response-format)
- [Troubleshooting Guide](#troubleshooting-guide)

---

## Project Overview

**CodeCraftHub** is a personal learning tracker built as a hands-on introduction to Spring Boot REST APIs.
Instead of a traditional database, it stores all course data in a plain `courses.json` file — keeping
the setup simple so you can focus entirely on understanding how REST APIs are structured and how the
Controller → Service → Repository pattern works in practice.

---

## Features

- **Full CRUD API** — Create, Read, Update, and Delete courses via HTTP
- **Zero database setup** — Data is persisted in a human-readable `courses.json` file
- **Auto-generated IDs** — Each new course gets a unique numeric ID starting from `1`
- **Automatic timestamps** — `created_at` is set by the server; you never need to send it
- **Status tracking** — Track each course as `Not Started`, `In Progress`, or `Completed`
- **Input validation** — Clear error messages for missing fields or invalid status values
- **Structured error responses** — Every error returns consistent JSON (no HTML error pages)
- **Beginner-friendly code** — Every file is thoroughly commented to explain the "why"

---

## Project Structure

```
codecrafthub/
├── src/
│   └── main/
│       ├── java/com/codecrafthub/
│       │   ├── CodeCraftHubApplication.java      # App entry point + ObjectMapper config
│       │   ├── controller/
│       │   │   └── CourseController.java         # HTTP layer — receives and responds to requests
│       │   ├── exception/
│       │   │   ├── CourseNotFoundException.java  # Thrown when a course ID doesn't exist
│       │   │   └── GlobalExceptionHandler.java  # Converts exceptions to clean JSON errors
│       │   ├── model/
│       │   │   └── Course.java                  # Course data model (fields + Jackson mappings)
│       │   └── service/
│       │       └── CourseService.java           # Business logic + JSON file read/write
│       └── resources/
│           ├── application.properties           # Server port + file path configuration
│           └── data/
│               └── courses.json                 # Flat-file data store (auto-created on startup)
└── pom.xml                                      # Maven dependencies
```

**How the layers connect:**

```
HTTP Request
     │
     ▼
CourseController      ← Handles routing, HTTP status codes
     │
     ▼
CourseService         ← Validates input, applies business rules
     │
     ▼
courses.json          ← Read and written via Jackson ObjectMapper
```

---

## Prerequisites

Make sure the following are installed before you begin:

| Tool    | Minimum Version | Check Command       | Download                              |
|---------|----------------|---------------------|---------------------------------------|
| Java JDK | 17            | `java -version`     | https://adoptium.net                  |
| Maven   | 3.6+           | `mvn -version`      | https://maven.apache.org/download.cgi |

> **Tip:** If you use IntelliJ IDEA, both Java and Maven are bundled — no separate installation needed.

---

## Installation

### Option A — Clone from Git (if hosted)

```bash
git clone https://github.com/your-username/codecrafthub.git
cd codecrafthub
```

### Option B — Unzip the downloaded project

```bash
unzip codecrafthub.zip
cd codecrafthub
```

### Install dependencies

Download all Maven dependencies declared in `pom.xml`:

```bash
mvn clean install
```

You should see `BUILD SUCCESS` at the end. This step only needs internet access the first time —
Maven caches all downloaded libraries locally.

---

## Running the Application

### Start the server

```bash
mvn spring-boot:run
```

### Expected startup output

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v3.2.5)

INFO  com.codecrafthub.CodeCraftHubApplication  - Starting CodeCraftHubApplication
INFO  com.codecrafthub.service.CourseService    - courses.json found at: src/main/resources/data/courses.json
INFO  com.codecrafthub.CodeCraftHubApplication  - Started CodeCraftHubApplication in 1.8 seconds
```

The API is now live at: **`http://localhost:8080`**

### Stop the server

Press `Ctrl + C` in your terminal.

### Change the port (optional)

Edit `src/main/resources/application.properties`:

```properties
server.port=9090   # Change from 8080 to any available port
```

---

## API Documentation

### Course Object

This is the JSON structure used across all endpoints.

#### Fields you send (request body for POST and PUT):

| Field         | Type   | Required | Description                                              |
|---------------|--------|----------|----------------------------------------------------------|
| `name`        | String | Yes      | The name of the course                                   |
| `description` | String | Yes      | What the course covers                                   |
| `target_date` | String | Yes      | Goal completion date — format must be `YYYY-MM-DD`       |
| `status`      | String | Yes      | Exactly one of: `Not Started`, `In Progress`, `Completed`|

#### Fields returned by the server (response body):

| Field        | Type   | Description                                     |
|--------------|--------|-------------------------------------------------|
| `id`         | Number | Auto-generated integer starting from `1`        |
| `created_at` | String | Server timestamp when the course was created    |
| + all above  |        | All request fields are echoed back              |

#### Full example of a course response:

```json
{
  "id": 1,
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-01",
  "status": "In Progress",
  "created_at": "2026-05-23T10:30:00"
}
```

---

### 1. POST /api/courses — Create a course

Creates a new course and saves it to `courses.json`.

**Request**

```
POST http://localhost:8080/api/courses
Content-Type: application/json
```

```json
{
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-01",
  "status": "Not Started"
}
```

**curl command**

```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot Basics",
    "description": "Learn to build REST APIs with Spring Boot",
    "target_date": "2026-09-01",
    "status": "Not Started"
  }'
```

**Response — `201 Created`**

```json
{
  "id": 1,
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-01",
  "status": "Not Started",
  "created_at": "2026-05-23T10:30:00"
}
```

---

### 2. GET /api/courses — List all courses

Returns every course currently stored in `courses.json`.

**Request**

```
GET http://localhost:8080/api/courses
```

**curl command**

```bash
curl -X GET http://localhost:8080/api/courses
```

**Response — `200 OK`** (with two courses)

```json
[
  {
    "id": 1,
    "name": "Spring Boot Basics",
    "description": "Learn to build REST APIs with Spring Boot",
    "target_date": "2026-09-01",
    "status": "In Progress",
    "created_at": "2026-05-23T10:30:00"
  },
  {
    "id": 2,
    "name": "Docker for Developers",
    "description": "Containerize your Spring Boot applications",
    "target_date": "2026-11-01",
    "status": "Not Started",
    "created_at": "2026-05-23T11:00:00"
  }
]
```

**Response — `200 OK`** (no courses yet)

```json
[]
```

---

### 3. GET /api/courses/{id} — Get one course

Returns a single course by its numeric ID.

**Request**

```
GET http://localhost:8080/api/courses/1
```

**curl command**

```bash
curl -X GET http://localhost:8080/api/courses/1
```

**Response — `200 OK`**

```json
{
  "id": 1,
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-01",
  "status": "In Progress",
  "created_at": "2026-05-23T10:30:00"
}
```

**Response — `404 Not Found`** (ID doesn't exist)

```json
{
  "timestamp": "2026-05-23T10:45:00",
  "status": 404,
  "error": "Not Found",
  "message": "Course not found with ID: 99"
}
```

---

### 4. PUT /api/courses/{id} — Update a course

Replaces all fields of an existing course. The `id` and `created_at` are never changed.

**Request**

```
PUT http://localhost:8080/api/courses/1
Content-Type: application/json
```

```json
{
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-15",
  "status": "In Progress"
}
```

**curl command**

```bash
curl -X PUT http://localhost:8080/api/courses/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot Basics",
    "description": "Learn to build REST APIs with Spring Boot",
    "target_date": "2026-09-15",
    "status": "In Progress"
  }'
```

**Response — `200 OK`**

```json
{
  "id": 1,
  "name": "Spring Boot Basics",
  "description": "Learn to build REST APIs with Spring Boot",
  "target_date": "2026-09-15",
  "status": "In Progress",
  "created_at": "2026-05-23T10:30:00"
}
```

> Note: `created_at` is preserved from the original — the server never overwrites it on update.

---

### 5. DELETE /api/courses/{id} — Delete a course

Permanently removes a course from `courses.json`.

**Request**

```
DELETE http://localhost:8080/api/courses/1
```

**curl command**

```bash
curl -X DELETE http://localhost:8080/api/courses/1
```

**Response — `204 No Content`**

```
(empty body — deletion was successful)
```

**Response — `404 Not Found`** (if ID doesn't exist)

```json
{
  "timestamp": "2026-05-23T10:50:00",
  "status": 404,
  "error": "Not Found",
  "message": "Course not found with ID: 99"
}
```

---

## HTTP Status Code Reference

| Code | Name             | Returned when                                          |
|------|------------------|--------------------------------------------------------|
| 200  | OK               | Successful GET or PUT                                  |
| 201  | Created          | Successful POST — new course was saved                 |
| 204  | No Content       | Successful DELETE — nothing to return                  |
| 400  | Bad Request      | Missing required field, invalid status, bad date format|
| 404  | Not Found        | No course exists with the given ID                     |
| 500  | Internal Server Error | File could not be read or written                 |

---

## Error Response Format

Every error returns the same JSON structure — no HTML, no stack traces:

```json
{
  "timestamp": "2026-05-23T10:45:00.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Human-readable explanation of what went wrong"
}
```

**Common error messages:**

| Scenario                            | Message                                                                           |
|-------------------------------------|-----------------------------------------------------------------------------------|
| `name` field missing                | `Field 'name' is required and cannot be empty.`                                   |
| `description` field missing         | `Field 'description' is required and cannot be empty.`                            |
| `target_date` field missing         | `Field 'target_date' is required. Use format: YYYY-MM-DD (e.g. "2026-09-01").`   |
| `status` field missing              | `Field 'status' is required. Must be one of: [Not Started, In Progress, Completed]` |
| Invalid status value                | `Invalid status: "Done". Allowed values are: [Not Started, In Progress, Completed]` |
| Wrong date format                   | `Malformed JSON request. Check your field names and value formats. Dates must be in YYYY-MM-DD format.` |
| Course ID not found                 | `Course not found with ID: 5`                                                     |

---

## Troubleshooting Guide

### App won't start — "Port 8080 already in use"

Something else is running on port 8080.

**Option A — Kill the process using the port:**

```bash
# macOS / Linux
lsof -ti:8080 | xargs kill -9

# Windows (Command Prompt)
netstat -ano | findstr :8080
taskkill /PID <PID_NUMBER> /F
```

**Option B — Change the app's port:**

In `src/main/resources/application.properties`:
```properties
server.port=9090
```

---

### App won't start — "BUILD FAILURE" or compilation errors

**Step 1** — Confirm your Java version is 17+:
```bash
java -version
```

**Step 2** — Clear Maven's cache and rebuild:
```bash
mvn clean install -U
```

The `-U` flag forces Maven to re-download all dependencies, fixing corrupted cache issues.

---

### Getting `400 Bad Request` — "Malformed JSON"

This means Jackson couldn't parse your request body. Common causes:

| Mistake | Fix |
|---|---|
| Date as `"01-09-2026"` | Use `"2026-09-01"` (YYYY-MM-DD order) |
| Status as `"in progress"` | Use `"In Progress"` (exact capitalisation) |
| Missing `Content-Type` header | Add `-H "Content-Type: application/json"` to your curl |
| Trailing comma in JSON | Remove commas after the last field in an object |

**Check your JSON is valid** at https://jsonlint.com before sending the request.

---

### Getting `404 Not Found` for a course I just created

IDs are assigned sequentially and never reused. If you created course ID `3` and then deleted it,
the next new course will be ID `4` — not `3`.

Run `GET /api/courses` to see all current courses and their IDs.

---

### `courses.json` is empty or shows `[]` after restart

The file is read from disk on every request, so data always persists across restarts.
However, if you moved the project folder or changed the path in `application.properties`,
the app may be writing to a different file than you expect.

Check the configured path:
```properties
# src/main/resources/application.properties
app.courses.file-path=src/main/resources/data/courses.json
```

The path is **relative to where you run `mvn spring-boot:run` from**, which should be the
project root (`codecrafthub/`).

---

### `courses.json` looks scrambled after editing it manually

If you edit `courses.json` directly, make sure the JSON stays valid. The required structure is:

```json
[
  {
    "id": 1,
    "name": "Course Name",
    "description": "Course description",
    "target_date": "2026-09-01",
    "status": "Not Started",
    "created_at": "2026-05-23T10:30:00"
  }
]
```

The file must be a JSON **array** (`[...]`), even if it contains only one course.
If the app fails to start after a manual edit, replace the file contents with `[]` and restart.

---

### curl not found on Windows

Use one of these alternatives:

- **PowerShell** (built-in on Windows 10+):
  ```powershell
  Invoke-RestMethod -Uri http://localhost:8080/api/courses -Method GET
  ```
- **Postman** — a GUI tool for testing APIs: https://www.postman.com/downloads/
- **IntelliJ HTTP Client** — built into IntelliJ IDEA Ultimate under `Tools → HTTP Client`

---

## What to Build Next

Once you're comfortable with this project, here are natural next steps:

1. **Add filtering** — `GET /api/courses?status=In+Progress` to filter courses by status
2. **Swap JSON for a real database** — Replace `CourseService` file I/O with Spring Data JPA + H2 or PostgreSQL. Your Controller won't need to change at all.
3. **Add input validation with Bean Validation** — Use `@NotBlank`, `@NotNull` annotations on `Course.java` with `spring-boot-starter-validation` instead of manual checks.
4. **Write unit tests** — Test `CourseService` with JUnit 5 and Mockito (already included via `spring-boot-starter-test`).
5. **Build a frontend** — Connect a React or plain HTML/JS UI to this API.

---

*Built as a learning project for Java + Spring Boot REST API fundamentals.*