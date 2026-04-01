# MAL2021 — Learning Management System (LMS)

**Module:** Software Development Tools and Practices  
**Assessment:** Assessment 2  
**Student ID:** BSSE2506008

---

## Links

| Resource | URL |
|---|---|
| YouTube Demo | https://youtu.be/vrStY8f1zpE?si=MTogd2aPZtC92TbY |

---

## Project Overview

A full-stack Learning Management System built with **Java Spring Boot** (REST API backend) and **Java Swing** (Desktop GUI client) demonstrating a comprehensive multi-layer software testing strategy.

### Part A — Spring Boot REST API
Exposes four main functional endpoints:

| Feature | Endpoint | Description |
|---|---|---|
| F1 | GET /api/students/{id}/enrollments | All enrollments for a specific student |
| F2 | GET /api/students/active | Students with at least one active enrollment |
| F3 | GET /api/instructors/most-active | Instructor with highest enrollment count |
| F4 | GET /api/instructors/no-enrollments | Instructors with zero enrollments |

### Part B — Java Swing Desktop GUI
Connects to the F2 Active Students endpoint and supports:
- Viewing all active students in a table
- Filtering students by course via dropdown
- Live search by name or email
- Sortable columns
- F5 keyboard shortcut to refresh

---

## Project Structure
```
demo/
├── src/
│   ├── main/java/com/example/demo/
│   │   ├── DemoApplication.java          ← Spring Boot entry point
│   │   ├── DataSeeder.java               ← Seeds sample data on startup
│   │   ├── controller/
│   │   │   └── LmsController.java        ← REST endpoints
│   │   ├── model/
│   │   │   ├── Student.java
│   │   │   ├── Instructor.java
│   │   │   ├── Course.java
│   │   │   └── Enrollment.java
│   │   ├── repository/
│   │   │   ├── StudentRepository.java
│   │   │   ├── InstructorRepository.java
│   │   │   ├── CourseRepository.java
│   │   │   └── EnrollmentRepository.java
│   │   ├── service/
│   │   │   └── LmsService.java
│   │   └── gui/
│   │       └── LmsClientApp.java         ← Swing desktop GUI
│   ├── main/resources/
│   │   └── application.properties
│   └── test/java/com/example/demo/
│       └── service/
│           ├── UnitTest.java             ← Unit tests (Mockito)
│           ├── IntegrationTest.java      ← Integration tests (H2)
│           └── GuiTest.java             ← GUI usability tests
└── pom.xml
```

---

## Technologies Used

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Programming language |
| Spring Boot | 4.0.3 | REST API framework |
| Spring Data JPA | 4.0.3 | ORM and database queries |
| H2 Database | 2.4.x | In-memory database |
| JUnit 5 | 6.0.3 | Test framework |
| Mockito | 5.5.0 | Mocking framework for unit tests |
| Java Swing | JDK 21 | Desktop GUI |
| Maven | 3.8+ | Build and dependency management |
| GitHub Actions | — | CI/CD pipeline |

---

## Getting Started

### Prerequisites
- Java 21+
- Maven 3.8+
- IntelliJ IDEA (recommended)

### Verify your Java version
```bash
java -version
# Should show: openjdk 21 or higher
```

### Clone the repository
```bash
git clone https://github.com/neohjiayi04/MAL2021Assesssment2.git
cd MAL2021Assesssment2/demo
```

---

## Running the Application

### Step 1 — Start the Spring Boot API

**Option A — Maven terminal:**
```bash
mvn spring-boot:run
```

**Option B — IntelliJ:**  
Open `DemoApplication.java` → click the green ▶ play button

**Expected console output:**
```
Started DemoApplication in 3.2 seconds
Sample data seeded successfully!
   4 instructors | 5 courses | 6 students | 11 enrollments
```

API is now running at **http://localhost:8080**

### Step 2 — Test the API in browser
```
http://localhost:8080/api/health
http://localhost:8080/api/students/active
http://localhost:8080/api/students/1/enrollments
http://localhost:8080/api/instructors/most-active
http://localhost:8080/api/instructors/no-enrollments
```

### Step 3 — Run the Swing GUI

> ⚠️ The Spring Boot API must be running first.

In IntelliJ: open `LmsClientApp.java` → click the green ▶ play button next to `main()`

To run both simultaneously in IntelliJ:  
**Run → Edit Configurations → DemoApplication → tick "Allow multiple instances"**

---

## Sample Data

The `DataSeeder.java` automatically populates the database on every startup:

### Instructors
| Name | Has Active Enrollments |
|---|---|
| Alice Johnson | ✅ Yes — most active |
| Bob Williams | ✅ Yes |
| Carol Martinez | ✅ Yes |
| Dave Brown | ❌ No |

### Students
| Name | Status |
|---|---|
| Emma Thompson | ✅ Active |
| Liam Garcia | ✅ Active |
| Olivia Davis | ✅ Active |
| Noah Wilson | ✅ Active |
| Sophia Moore | ✅ Active |
| James Anderson | ❌ Inactive only |

---

## Running the Tests

### Run all tests

In IntelliJ, right-click the **`test`** folder → **Run 'All Tests'**

### Run individual test classes

**Unit Tests (UnitTest.java)**  
Right-click `UnitTest.java` → **Run 'UnitTest'**  
> No database or server needed — uses Mockito mocks only

**Integration Tests (IntegrationTest.java)**  
Right-click `IntegrationTest.java` → **Run 'IntegrationTest'**  
> Starts a real H2 database automatically — no server needed

**GUI Usability Tests (GuiTest.java)**  
Right-click `GuiTest.java` → **Run 'GuiTest'**  
> Runs in headless mode — no display or server needed

### Expected results
```
UnitTest        — 8 tests  — ALL PASS — ~2 seconds
IntegrationTest — 4 tests  — ALL PASS — ~959 ms
GuiTest         — 17 tests — ALL PASS — ~498 ms
```
---

## Test Strategy Summary

| Layer | Framework | Test Class | Tests | Result |
|---|---|---|---|---|
| Unit | JUnit 5 + Mockito | UnitTest.java | 8 | ✅ All Pass |
| Integration | JUnit 5 + Spring Boot | IntegrationTest.java | 4 | ✅ All Pass |
| Functional | Manual / Browser | Section 7 of report | 10 | ✅ Manual verified |
| Usability | JUnit 5 Headless | GuiTest.java | 17 | ✅ All Pass |

---

## CI/CD Pipeline

GitHub Actions runs automatically on every push and pull request

---

## GUI Features

| Feature | Description |
|---|---|
| Course dropdown | Select a course to view enrolled students |
| Show All button | Reset to all active students view |
| Live search | Filter by name or email as you type |
| Sortable columns | Click any column header to sort |
| Student count | Shows "Showing N student(s)" — updates on filter |
| Refresh button | Reloads data from API |
| F5 shortcut | Keyboard shortcut for refresh |
| Error banner | Inline dismissible banner if API is unreachable |
| Status bar | Shows last loaded time and API URL |
```

---
