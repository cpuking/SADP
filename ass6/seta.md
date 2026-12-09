# Assignment 6: Microservices - Set A

> First read `setup.md` (ports, how to run several services) and `ass5/setup.md` (Spring Boot basics).
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. Student Management Microservice

**Problem:** Develop a module as a microservice to create a student management application using Spring Boot in Java.

**Idea:** A self-contained service that owns the `Student` data (H2) and exposes CRUD over REST on **port 8081**. Other services/clients reach it only through HTTP. The gateway (Set C) will later sit in front of it.

**Spring Initializr:** Maven, Java 17, Artifact `student-service`, Package `com.example.student`, Dependencies: **Spring Web, Spring Data JPA, H2 Database**

**Project structure:**

```text
student-service/
├── src/main/
│   ├── java/com/example/student/
│   │   ├── Student.java
│   │   ├── StudentController.java
│   │   ├── StudentRepository.java
│   │   └── StudentServiceApplication.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a6a1-student-service/`):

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
spring.application.name=student-service
server.port=8081
spring.datasource.url=jdbc:h2:mem:studentdb
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/student/StudentServiceApplication.java`

```java
package com.example.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}
```

#### `src/main/java/com/example/student/Student.java`

```java
package com.example.student;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String course;
    private String email;

    public Student() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

#### `src/main/java/com/example/student/StudentController.java`

```java
package com.example.student;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Student> all() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Student one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody Student s) {
        s.setId(null);
        return repository.save(s);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @RequestBody Student in) {
        Student s = one(id);
        s.setName(in.getName());
        s.setCourse(in.getCourse());
        s.setEmail(in.getEmail());
        return repository.save(s);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { repository.delete(one(id)); }
}
```

#### `src/main/java/com/example/student/StudentRepository.java`

```java
package com.example.student;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> { }
```

**Run:**

```bash
cd student-service
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started StudentServiceApplication in ... seconds` when it is ready.

**Test:**

```bash
curl -s -X POST localhost:8081/students -H "Content-Type: application/json" \
  -d '{"name":"Rohan Joshi","course":"MSc CS","email":"rohan@mail.com"}'
curl -s -X POST localhost:8081/students -H "Content-Type: application/json" \
  -d '{"name":"Meera Nair","course":"MSc CS","email":"meera@mail.com"}'
curl -s localhost:8081/students
curl -s localhost:8081/students/1
curl -s -X PUT localhost:8081/students/1 -H "Content-Type: application/json" \
  -d '{"name":"Rohan Joshi","course":"MSc DS","email":"rohan@mail.com"}'
curl -s -i -X DELETE localhost:8081/students/2
```

**Viva:**
- Why does each microservice have its own port (and ideally its own database)?
- Advantages and disadvantages of microservices over a monolith? (independent deploy/scale vs network calls, distributed complexity)
- What makes this service 'independent'? (own process, own data, REST API as its only door)

---

## Q2. Employees of a Specific Department

**Problem:** Create a microservice to display the details of all employees of a specific department.

**Idea:** This is the **same project as Assignment 5 Set B Q2** (`a5b2-employee-service`, flat file, port 8082). The endpoint that answers this question is already there:

```java
// EmployeeController.java  (from ass5/setb.md, Q2)
@GetMapping("/dept/{deptName}")
public List<Employee> byDepartment(@PathVariable String deptName) {
    return repository.findAll().stream()
            .filter(x -> x.deptName().equalsIgnoreCase(deptName))
            .toList();
}
```

So: copy/open that project, run it, add employees, then call the department endpoint.

**Code:** see `ass5/setb.md` Q2, or the folder `ass5/projects/a5b2-employee-service/`.

**Test:**

```bash
cd employee-service && mvn spring-boot:run        # port 8082
curl -s -X POST localhost:8082/employees -H "Content-Type: application/json" -d '{"eno":101,"ename":"Amit Patil","designation":"Developer","deptName":"IT","salary":55000}'
curl -s -X POST localhost:8082/employees -H "Content-Type: application/json" -d '{"eno":103,"ename":"Kiran Rao","designation":"DevOps","deptName":"IT","salary":62000}'
curl -s -X POST localhost:8082/employees -H "Content-Type: application/json" -d '{"eno":102,"ename":"Sneha Kale","designation":"Tester","deptName":"QA","salary":48000}'
curl -s localhost:8082/employees/dept/IT
```

Expected: a JSON array with only Amit Patil and Kiran Rao.

**Viva:**
- How does `@PathVariable` map `{deptName}` from the URL?
- How would the gateway expose this service? (add a route for `/employees/**` - already in `GatewayConfig`)

---
