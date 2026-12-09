# Employee Management REST API

![Build](https://github.com/Mahalaxmi2003/employee-management-api/actions/workflows/ci.yml/badge.svg)

A REST API to **create, read, update and delete** employee records, built with **Java 17, Spring Boot 3, Spring Data JPA and MySQL**.

## Features
- Full CRUD on `/api/employees`, plus filtering by department
- Input validation (required fields, valid email, salary > 0, joining date not in the future)
- Duplicate email check, returning **409 Conflict**
- Clear JSON error responses from a global exception handler (400 / 404 / 409)
- Layered design: **Controller → Service → Repository**
- Unit tests (JUnit 5 + Mockito), controller tests (MockMvc) and an integration test on an in-memory H2 database
- GitHub Actions builds the project and runs all tests on every push

## Tech Stack
Java 17 · Spring Boot 3 · Spring Data JPA · Hibernate · MySQL · JUnit 5 · Mockito · Maven · GitHub Actions

## API Endpoints
| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/employees` | List all employees | 200 |
| GET | `/api/employees?department=IT` | Filter by department | 200 |
| GET | `/api/employees/{id}` | Get one employee | 200 / 404 |
| POST | `/api/employees` | Create an employee | 201 / 400 / 409 |
| PUT | `/api/employees/{id}` | Update an employee | 200 / 404 |
| DELETE | `/api/employees/{id}` | Delete an employee | 204 / 404 |

### Example request
```http
POST /api/employees
Content-Type: application/json

{
  "firstName": "Anita",
  "lastName": "Sharma",
  "email": "anita@example.com",
  "department": "IT",
  "salary": 50000,
  "joiningDate": "2024-07-01"
}
```

### Example validation error (400)
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "email": "Email must be valid",
    "salary": "Salary must be greater than 0"
  }
}
```

## Project Structure
```
src/main/java/com/mahalaxmi/employee/
├── controller/EmployeeController.java     # REST endpoints
├── service/EmployeeService.java           # business rules
├── repository/EmployeeRepository.java     # database access (Spring Data JPA)
├── model/Employee.java                    # JPA entity with validation
└── exception/                             # custom exceptions + global handler
```

## How to Run
**Requirements:** Java 17+, Maven, MySQL 8

```bash
# Set your MySQL username and password (defaults are root / root)
export DB_USERNAME=root
export DB_PASSWORD=yourpassword

mvn spring-boot:run
```
The API starts on `http://localhost:8080`. The `employee_db` database and `employees` table are created automatically. Test the endpoints with **Postman** or curl:
```bash
curl http://localhost:8080/api/employees
```

## Run Tests
```bash
mvn test
```
Tests use an in-memory H2 database, so MySQL is not needed to run them.
