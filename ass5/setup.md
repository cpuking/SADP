# Assignment 5: Spring Framework - common setup (read once)

> **Status note:** the Java in these projects was syntax-checked, but the projects could **not** be built or run in the environment they were written in (no access to Maven Central). Run each one once at home before the exam and fix any typo you find.

## 1. What you need
- **JDK 17 or newer** (`java -version`). Spring Boot 3.x does not run on Java 8/11.
- **Maven** (`mvn -v`) or just Eclipse/STS (it has Maven built in).
- Eclipse + **Spring Tools 4** (Help -> Eclipse Marketplace -> "Spring Tools 4"), or STS, or VS Code with "Spring Boot Extension Pack".
- **curl** or Postman for testing the REST APIs.

## 2. Create a project (3 ways)

**A. Spring Initializr (browser)** - https://start.spring.io
Project: *Maven*, Language: *Java*, Spring Boot: *3.5.x* , Packaging: *Jar*, Java: *17*. Add the dependencies listed in each question, Generate, unzip, open in Eclipse (File -> Import -> Existing Maven Projects).

**B. STS / Eclipse wizard** - File -> New -> *Spring Starter Project* (same fields; needs internet to fetch the dependency list).

**C. Manual (no internet for the wizard)** - File -> New -> Maven Project (skip archetype), replace `pom.xml` with the template in section 6 and use the dependency block of the question. Create the package and classes by hand.

**Important:** the package of your classes must be the **same as, or below,** the package of the `@SpringBootApplication` class, otherwise Spring does not find your controllers (component scan). In each question the package is `com.example.<name>`.

## 3. Run
```bash
mvn spring-boot:run
```
or in Eclipse: right click the project -> *Run As -> Spring Boot App* (or *Java Application* on the `...Application` class). Success message: `Started ...Application in 3.2 seconds`. Stop with Ctrl+C / the red square.

## 4. Test
Terminal (Ubuntu):
```bash
curl -s localhost:8080/api/employees
curl -s -X POST localhost:8080/api/employees -H "Content-Type: application/json" -d '{"name":"Amit"}'
```
Browser works for GET requests. Use Postman for POST/PUT/DELETE if you prefer a GUI (Body -> raw -> JSON).
H2 database console (JPA projects): http://localhost:8080/h2-console -> JDBC URL exactly as in `application.properties` (e.g. `jdbc:h2:mem:hrdb`), user `sa`, empty password.

## 5. Spring in 60 seconds (for viva)
- **IoC (Inversion of Control):** Spring creates and manages the objects (beans); you don't call `new`.
- **DI (Dependency Injection):** Spring passes a bean's dependencies into it - constructor injection (used in all these projects), setter injection or field injection (`@Autowired`). Gives loose coupling and easy testing.
- **Stereotype annotations:** `@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController` - mark classes as beans.
- **`@SpringBootApplication`** = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`.
- **Spring Data JPA:** you write an interface `extends JpaRepository<Entity, Id>`; Spring generates the implementation (`findAll`, `save`, `findByDepartment`, ...).
- **Spring MVC flow:** request -> `DispatcherServlet` -> handler mapping -> controller -> (view resolver -> view) or JSON via `HttpMessageConverter`.
- **AOP:** cross-cutting concerns (logging, transactions, security) kept out of business code; `@Transactional` works through AOP proxies.
- **`@RestController`** = `@Controller` + `@ResponseBody` (returns JSON, not a view name).

## 6. Full `pom.xml` template (Spring Boot 3.5, Java 17)
Change `artifactId`/`name` and the `<dependencies>` block per question.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.8</version>
    <relativePath/>
  </parent>

  <groupId>com.example</groupId>
  <artifactId>hr-app</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <name>hr-app</name>

  <properties>
    <java.version>17</java.version>
  </properties>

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

  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>
```

## 7. Troubleshooting

| Problem | Fix |
|---|---|
| `Port 8080 was already in use` | stop the other app, or add `server.port=8090` in `application.properties` |
| `package javax.persistence does not exist` | Boot 3 uses `jakarta.*`. If your lab only has Java 11, use Boot **2.7.x** and replace `jakarta.` with `javax.` in the imports |
| `Failed to configure a DataSource` | the **H2** dependency is missing in `pom.xml` |
| 404 / *Whitelabel Error Page* | wrong URL, or the controller is not in the same/sub package of the `@SpringBootApplication` class |
| Eclipse shows red errors after editing `pom.xml` | right click project -> Maven -> *Update Project* (Alt+F5) |
| `Unsupported class file major version` | JDK is older than 17; set Project -> Properties -> Java Compiler to 17 |

> **If Initializr only offers Spring Boot 4.x:** the code uses only standard Spring annotations and should work, but it was written for 3.5 and not tried on 4.x. Take the starter names from the generated `pom.xml` (Boot 4 split some starters into smaller modules).
