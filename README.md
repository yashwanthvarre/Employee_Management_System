# Employee Management System

[![CI](https://github.com/yashwanthvarre/Employee_Management_System/actions/workflows/ci.yml/badge.svg)](https://github.com/yashwanthvarre/Employee_Management_System/actions/workflows/ci.yml)

A simple Spring Boot REST API for basic CRUD operations on employee records. The application uses **Spring Boot**, **Spring Data JPA** and **Java Bean Validation** to provide a clean separation between the web layer, service layer and persistence layer.

## Features

- **RESTful endpoints** to create, read, update and delete employees.
- **DTO layer** for request/response validation (`EmployeeCreateDTO`, `EmployeeUpdateDTO`, `EmployeeDTO`).
- **Service layer** encapsulating business logic (`EmployeeService`) and mapping between DTOs and entities.
- **Repository layer** using Spring Data JPA (`EmployeeRepository`).
- **Custom exception handling** with consistent JSON error responses via `GlobalExceptionHandler`.
- **Model entity** (`Employee`) with JPA annotations.
- Built with Maven and the provided Maven wrapper (`mvnw`).

## Project Structure

```text
Employee_Management_System/
├── src/main/java/com/example/demo
│   ├── controller      → REST controller
│   ├── dto             → Data Transfer Objects
│   ├── exception       → Custom exceptions & handlers
│   ├── mapper          → Entity–DTO mapper
│   ├── model           → JPA entities
│   ├── repository      → Spring Data repositories
│   └── service         → Business logic
├── src/main/resources → application.properties (H2 in-memory DB)
└── src/test/java/com/example/demo
    ├── service         → EmployeeService unit tests (Mockito)
    ├── mapper          → EmployeeMapper unit tests
    └── controller      → full-stack API tests (MockMvc + H2)
```

### Key Components

| Layer/Component | Purpose |
| --- | --- |
| **`EmployeeController`** | Exposes REST endpoints (`GET /employees`, `GET /employees/{id}`, `POST /employees`, `PUT /employees/{id}`, `DELETE /employees/{id}`). |
| **`EmployeeService`** | Implements business logic: retrieving all employees, fetching by ID with exception handling, creating new employees, updating existing ones and deleting by ID. |
| **`EmployeeRepository`** | Extends `JpaRepository<Employee, Long>`, providing CRUD operations. |
| **`Employee`** | JPA entity representing an employee. Fields: `id` (auto-generated), `name` and `role`. |
| **DTO Classes** | `EmployeeCreateDTO`, `EmployeeUpdateDTO`, `EmployeeDTO` used to validate input and shape output. |
| **Mapper** | Converts between DTOs and `Employee` entity; updates existing entities by copying non‑null fields. |
| **GlobalExceptionHandler** | Catches exceptions (like `NotFoundException` and validation errors) and returns consistent JSON error payloads. |

## API Endpoints

| Method & Path | Description | Success | Errors |
| --- | --- | --- | --- |
| `GET /employees` | List all employees | `200` | – |
| `GET /employees/{id}` | Get one employee | `200` | `404` not found, `400` non-numeric id |
| `POST /employees` | Create an employee. `name` and `role` are required, 2–50 characters | `201` | `400` validation / malformed JSON |
| `PUT /employees/{id}` | Partial update. Omitted fields are kept, and provided fields must be 2–50 non-blank characters | `200` | `400`, `404` |
| `DELETE /employees/{id}` | Delete an employee | `204` | `404` |

Every error uses the same JSON shape:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/employees",
  "errors": { "name": "Name must be 2-50 characters" }
}
```

Unknown paths return `404` and unsupported methods return `405`, both in the same format rather than as server errors.

## Running the Application

1. **Prerequisites**: Java 17+ and Maven installed (or use the provided Maven wrapper).
2. **Clone the repository**:
   ```bash
   git clone https://github.com/yashwanthvarre/Employee_Management_System.git
   cd Employee_Management_System
   ```
3. **Build and run**:
   ```bash
   ./mvnw spring-boot:run
   ```
   The application will start on `http://localhost:8080`.

4. **Testing the API**:
   - Get all employees:
     ```bash
     curl http://localhost:8080/employees
     ```
   - Create a new employee:
     ```bash
     curl -X POST -H "Content-Type: application/json" \
       -d '{"name":"Alice","role":"Engineer"}' \
       http://localhost:8080/employees
     ```

## Testing

```bash
./mvnw test
```

- **`EmployeeServiceTest`**: business logic in isolation, with the repository mocked by Mockito (lookups, partial updates, and not-found handling for get, update and delete).
- **`EmployeeMapperTest`**: DTO ↔ entity mapping, including null handling.
- **`EmployeeApiIntegrationTest`**: real HTTP requests through MockMvc to the controller, service, JPA and H2. Covers every status code above, validation messages, the error-body shape, and the 404/405 handling for unknown routes.

CI runs the full suite on every push.
