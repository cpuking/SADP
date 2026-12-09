# Assignment 5: Spring Framework - Set A

> First read `setup.md` (JDK 17, creating the project, running, testing, troubleshooting).
> Read it: `curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass5/setup.md | less`
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. HR Application

**Problem:** Design a simple HR application using the Spring Framework.

**Idea:** Spring Boot REST API. `Employee` is a JPA entity, `EmployeeRepository` (Spring Data JPA) talks to an in-memory H2 database, `EmployeeController` exposes CRUD endpoints. The repository is injected into the controller through the constructor (DI).

**Spring Initializr:** Maven, Java 17, Group `com.example`, Artifact `hr-app`, Package `com.example.hr`, Dependencies: **Spring Web, Spring Data JPA, H2 Database**

**Project structure:**

```text
hr-app/
├── src/main/
│   ├── java/com/example/hr/
│   │   ├── Employee.java
│   │   ├── EmployeeController.java
│   │   ├── EmployeeRepository.java
│   │   └── HrApplication.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5a1-hr-app/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>com.h2database</groupId>
      <artifactId>h2</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
```

**Code:**

#### `src/main/resources/application.properties`

```properties
spring.application.name=hr-app
server.port=8080

# In-memory H2 database
spring.datasource.url=jdbc:h2:mem:hrdb
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Browse DB at http://localhost:8080/h2-console
spring.h2.console.enabled=true

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/hr/HrApplication.java`

```java
package com.example.hr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HrApplication {
    public static void main(String[] args) {
        SpringApplication.run(HrApplication.class, args);
    }
}
```

#### `src/main/java/com/example/hr/Employee.java`

```java
package com.example.hr;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String designation;
    private String department;
    private double salary;

    public Employee() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
}
```

#### `src/main/java/com/example/hr/EmployeeController.java`

```java
package com.example.hr;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository repository;      // constructor injection (DI)

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Employee> getAll(@RequestParam(required = false) String department) {
        if (department != null) return repository.findByDepartment(department);
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Employee getOne(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee create(@RequestBody Employee employee) {
        employee.setId(null);
        return repository.save(employee);
    }

    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id, @RequestBody Employee e) {
        Employee existing = getOne(id);
        existing.setName(e.getName());
        existing.setDesignation(e.getDesignation());
        existing.setDepartment(e.getDepartment());
        existing.setSalary(e.getSalary());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        repository.deleteById(id);
    }
}
```

#### `src/main/java/com/example/hr/EmployeeRepository.java`

```java
package com.example.hr;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartment(String department);   // query derived from method name
}
```

**Run:**

```bash
cd hr-app
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started HrApplication in ... seconds` when it is ready.

**Test:**

```bash
curl -s -X POST localhost:8080/api/employees -H "Content-Type: application/json" \
  -d '{"name":"Amit","designation":"Developer","department":"IT","salary":50000}'
curl -s -X POST localhost:8080/api/employees -H "Content-Type: application/json" \
  -d '{"name":"Sneha","designation":"HR Manager","department":"HR","salary":60000}'
curl -s localhost:8080/api/employees
curl -s "localhost:8080/api/employees?department=IT"
curl -s -X PUT localhost:8080/api/employees/1 -H "Content-Type: application/json" \
  -d '{"name":"Amit","designation":"Senior Developer","department":"IT","salary":65000}'
curl -s -i -X DELETE localhost:8080/api/employees/2
```

Expected (first call): `{"id":1,"name":"Amit","designation":"Developer","department":"IT","salary":50000.0}` and `HTTP/1.1 204` for the delete. Unknown id -> `404`.

**Viva:**
- What is Dependency Injection? Where is it used here? (repository injected into the controller's constructor)
- What does `JpaRepository` give you without writing any code? How is `findByDepartment` implemented?
- Difference between `@Controller` and `@RestController`?
- What is `@Entity` / `@Id` / `@GeneratedValue`?
- What is auto-configuration? (Boot sees H2 + JPA on the classpath and configures the DataSource for you)

---

## Q2. Task Management API

**Problem:** Create a task management API where users can manage tasks, categories and due dates.

**Idea:** Two entities with a many-to-one relationship (`Task` -> `Category`). `dueDate` is a `LocalDate`. A derived query finds overdue (not completed, due before today) tasks. `@Valid` + `@NotBlank` rejects empty titles.

**Spring Initializr:** Maven, Java 17, Artifact `task-api`, Package `com.example.tasks`, Dependencies: **Spring Web, Spring Data JPA, H2 Database, Validation**

**Project structure:**

```text
task-api/
├── src/main/
│   ├── java/com/example/tasks/
│   │   ├── Category.java
│   │   ├── CategoryController.java
│   │   ├── CategoryRepository.java
│   │   ├── Task.java
│   │   ├── TaskApplication.java
│   │   ├── TaskController.java
│   │   └── TaskRepository.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5a2-task-api/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>com.h2database</groupId>
      <artifactId>h2</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
```

**Code:**

#### `src/main/resources/application.properties`

```properties
spring.application.name=task-api
server.port=8080

spring.datasource.url=jdbc:h2:mem:taskdb
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.h2.console.enabled=true

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/tasks/TaskApplication.java`

```java
package com.example.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskApplication.class, args);
    }
}
```

#### `src/main/java/com/example/tasks/Category.java`

```java
package com.example.tasks;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category name is required")
    private String name;

    public Category() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
```

#### `src/main/java/com/example/tasks/CategoryController.java`

```java
package com.example.tasks;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) { this.categories = categories; }

    @GetMapping
    public List<Category> all() { return categories.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@Valid @RequestBody Category category) {
        category.setId(null);
        return categories.save(category);
    }
}
```

#### `src/main/java/com/example/tasks/CategoryRepository.java`

```java
package com.example.tasks;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> { }
```

#### `src/main/java/com/example/tasks/Task.java`

```java
package com.example.tasks;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private LocalDate dueDate;
    private boolean completed;

    @ManyToOne
    private Category category;

    public Task() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
```

#### `src/main/java/com/example/tasks/TaskController.java`

```java
package com.example.tasks;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository tasks;
    private final CategoryRepository categories;

    public TaskController(TaskRepository tasks, CategoryRepository categories) {
        this.tasks = tasks;
        this.categories = categories;
    }

    @GetMapping
    public List<Task> all(@RequestParam(required = false) Long categoryId) {
        return (categoryId == null) ? tasks.findAll() : tasks.findByCategoryId(categoryId);
    }

    @GetMapping("/overdue")
    public List<Task> overdue() {
        return tasks.findByDueDateBeforeAndCompletedFalse(LocalDate.now());
    }

    @GetMapping("/{id}")
    public Task one(@PathVariable Long id) {
        return tasks.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody Task task) {
        task.setId(null);
        task.setCategory(resolveCategory(task.getCategory()));
        return tasks.save(task);
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody Task in) {
        Task t = one(id);
        t.setTitle(in.getTitle());
        t.setDescription(in.getDescription());
        t.setDueDate(in.getDueDate());
        t.setCompleted(in.isCompleted());
        t.setCategory(resolveCategory(in.getCategory()));
        return tasks.save(t);
    }

    @PatchMapping("/{id}/complete")
    public Task complete(@PathVariable Long id) {
        Task t = one(id);
        t.setCompleted(true);
        return tasks.save(t);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tasks.delete(one(id));
    }

    private Category resolveCategory(Category c) {
        if (c == null || c.getId() == null) return null;
        return categories.findById(c.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category does not exist"));
    }
}
```

#### `src/main/java/com/example/tasks/TaskRepository.java`

```java
package com.example.tasks;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByCategoryId(Long categoryId);
    List<Task> findByDueDateBeforeAndCompletedFalse(LocalDate date);   // overdue tasks
}
```

**Run:**

```bash
cd task-api
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started TaskApplication in ... seconds` when it is ready.

**Test:**

```bash
curl -s -X POST localhost:8080/api/categories -H "Content-Type: application/json" -d '{"name":"Study"}'
curl -s -X POST localhost:8080/api/tasks -H "Content-Type: application/json" \
  -d '{"title":"Finish SADP lab","description":"Assignments 1-6","dueDate":"2026-12-20","category":{"id":1}}'
curl -s -X POST localhost:8080/api/tasks -H "Content-Type: application/json" \
  -d '{"title":"Old task","dueDate":"2020-01-01","category":{"id":1}}'
curl -s localhost:8080/api/tasks
curl -s "localhost:8080/api/tasks?categoryId=1"
curl -s localhost:8080/api/tasks/overdue
curl -s -X PATCH localhost:8080/api/tasks/1/complete
curl -s -i -X POST localhost:8080/api/tasks -H "Content-Type: application/json" -d '{"title":""}'
```

Expected: the overdue call returns only "Old task"; the last call returns `400 Bad Request` (title is required).

**Viva:**
- What does `@ManyToOne` do? Which table gets the foreign key?
- What is a derived query method? Explain `findByDueDateBeforeAndCompletedFalse`.
- How does `@Valid` work and what happens when validation fails? (`MethodArgumentNotValidException` -> 400)
- Why `@PathVariable` vs `@RequestParam`?
- Why does the controller return `201 Created` for POST? (`@ResponseStatus`)

---

## Q3. User Registration and Login with Validation

**Problem:** Simple user registration and login module using Spring Boot; validate the registration fields.

**Idea:** `RegisterRequest` (a record) carries validation annotations (`@NotBlank`, `@Size`, `@Email`, `@Pattern`). `@Valid` triggers them; a `@RestControllerAdvice` turns failures into a JSON `{field: message}`. Passwords are stored as **BCrypt hashes** (never plain text) using `spring-security-crypto`. This is *not* full Spring Security (that would lock every URL behind its own login page), only the password encoder.

**Spring Initializr:** Maven, Java 17, Artifact `user-auth`, Package `com.example.auth`, Dependencies: **Spring Web, Spring Data JPA, H2 Database, Validation**. Do **not** tick *Spring Security*; instead add this one dependency by hand to `pom.xml`: `org.springframework.security:spring-security-crypto` (it's already in the block below).

**Project structure:**

```text
user-auth/
├── src/main/
│   ├── java/com/example/auth/
│   │   ├── AuthApplication.java
│   │   ├── AuthController.java
│   │   ├── GlobalExceptionHandler.java
│   │   ├── LoginRequest.java
│   │   ├── PasswordConfig.java
│   │   ├── RegisterRequest.java
│   │   ├── User.java
│   │   └── UserRepository.java
│   └── resources/
│       ├── static/
│       │   └── index.html
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5a3-user-auth/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>com.h2database</groupId>
      <artifactId>h2</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.security</groupId>
      <artifactId>spring-security-crypto</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
```

**Code:**

#### `src/main/resources/application.properties`

```properties
spring.application.name=user-auth
server.port=8080
spring.datasource.url=jdbc:h2:mem:authdb
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/auth/AuthApplication.java`

```java
package com.example.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
```

#### `src/main/java/com/example/auth/AuthController.java`

```java
package com.example.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest req) {
        if (users.existsByEmail(req.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");

        User saved = users.save(new User(req.name(), req.email(), encoder.encode(req.password())));
        return Map.of("message", "Registration successful", "id", saved.getId());
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest req) {
        User user = users.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!encoder.matches(req.password(), user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");

        return Map.of("message", "Login successful", "name", user.getName());
    }
}
```

#### `src/main/java/com/example/auth/GlobalExceptionHandler.java`

```java
package com.example.auth;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns validation failures into a clean JSON { field : message }
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
          .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));
        return errors;
    }
}
```

#### `src/main/java/com/example/auth/LoginRequest.java`

```java
package com.example.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Password is required") String password) { }
```

#### `src/main/java/com/example/auth/PasswordConfig.java`

```java
package com.example.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();       // one-way hash, never store plain passwords
    }
}
```

#### `src/main/java/com/example/auth/RegisterRequest.java`

```java
package com.example.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 50, message = "Name must be 3 to 50 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(regexp = ".*\\d.*", message = "Password must contain at least one digit")
        String password) { }
```

#### `src/main/java/com/example/auth/User.java`

```java
package com.example.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")          // "user" is a reserved word in H2
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(unique = true)
    private String email;
    private String passwordHash;

    public User() { }
    public User(String name, String email, String passwordHash) {
        this.name = name; this.email = email; this.passwordHash = passwordHash;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
```

#### `src/main/java/com/example/auth/UserRepository.java`

```java
package com.example.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

#### `src/main/resources/static/index.html`

```html
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Register / Login</title>
  <style>
    body { font-family: Arial; margin: 30px; }
    form { border: 1px solid #ccc; padding: 15px; margin-bottom: 20px; width: 320px; }
    input { display: block; margin: 6px 0; padding: 6px; width: 95%; }
    pre { background: #f4f4f4; padding: 10px; }
  </style>
</head>
<body>
  <h2>Register</h2>
  <form id="reg">
    <input name="name" placeholder="Name">
    <input name="email" placeholder="Email">
    <input name="password" type="password" placeholder="Password">
    <button>Register</button>
  </form>

  <h2>Login</h2>
  <form id="log">
    <input name="email" placeholder="Email">
    <input name="password" type="password" placeholder="Password">
    <button>Login</button>
  </form>

  <pre id="out">Server response appears here</pre>

  <script>
    function hook(id, url) {
      document.getElementById(id).addEventListener('submit', async e => {
        e.preventDefault();
        const body = Object.fromEntries(new FormData(e.target));
        const r = await fetch(url, { method: 'POST',
                                     headers: { 'Content-Type': 'application/json' },
                                     body: JSON.stringify(body) });
        document.getElementById('out').textContent = r.status + '\n' + await r.text();
      });
    }
    hook('reg', '/api/auth/register');
    hook('log', '/api/auth/login');
  </script>
</body>
</html>
```

**Run:**

```bash
cd user-auth
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started AuthApplication in ... seconds` when it is ready.

**Test (terminal):**

```bash
curl -s -i -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Amit Patil","email":"amit@mail.com","password":"secret1"}'
curl -s -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Al","email":"not-an-email","password":"abc"}'
curl -s -i -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Amit Patil","email":"amit@mail.com","password":"secret1"}'
curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"amit@mail.com","password":"secret1"}'
curl -s -i -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"amit@mail.com","password":"wrong"}'
```

Expected: 1st -> `201` + `"Registration successful"`; 2nd -> `400` with one message per bad field (name length, email format, password rule); 3rd -> `409` (email already registered); 4th -> `Login successful`; 5th -> `401`.

**Test (browser):** open `http://localhost:8080/` - the simple forms in `static/index.html` call the same endpoints.

**Viva:**
- Why hash passwords? Hashing vs encryption? What is BCrypt (salted, slow on purpose)?
- Which annotations are used for validation and which dependency provides them?
- What does `@RestControllerAdvice` do?
- Why is the table called `users` and not `user`? (reserved word in H2)
- How would you add real sessions/JWT? (Spring Security)

---
